import com.sun.net.httpserver.*;
import java.io.*; import java.net.*; import java.sql.*; import java.nio.file.*;
import java.util.*; import java.util.concurrent.*;

public class Server {
  static final List<String[]> mem = new CopyOnWriteArrayList<>();
  static int nextId = 1;
  static String env(String k, String d){ String v=System.getenv(k); return v==null||v.isBlank()?d:v; }
  static Connection db() throws Exception {
    String url = System.getenv("DB_URL");
    if (url==null||url.isBlank()) return null;
    Connection c = DriverManager.getConnection(url, env("DB_USER","root"), env("DB_PASSWORD",""));
    c.createStatement().execute("CREATE TABLE IF NOT EXISTS complaints(id INT AUTO_INCREMENT PRIMARY KEY,name VARCHAR(100),area VARCHAR(100),problem VARCHAR(100),status VARCHAR(50) DEFAULT 'Pending')");
    return c;
  }
  static Map<String,String> query(String q) throws Exception {
    Map<String,String> m=new HashMap<>();
    if(q!=null) for(String p:q.split("&")){ String[] kv=p.split("=",2); if(kv.length==2) m.put(kv[0],URLDecoder.decode(kv[1],"UTF-8")); }
    return m;
  }
  static void send(HttpExchange e,int code,String body) throws IOException {
    byte[] b=body.getBytes("UTF-8"); e.sendResponseHeaders(code,b.length); e.getResponseBody().write(b); e.close();
  }
  public static void main(String[] a) throws Exception {
    int port=Integer.parseInt(env("PORT","8080"));
    HttpServer s=HttpServer.create(new InetSocketAddress(port),0);
    s.createContext("/",e->{
      String p=e.getRequestURI().getPath(); if(p.equals("/"))p="/index.html";
      try{
        Path f=Path.of("."+p).normalize();
        if(!f.startsWith(Path.of(".").normalize())||!Files.isRegularFile(f)){send(e,404,"Not found");return;}
        byte[] b=Files.readAllBytes(f);
        e.getResponseHeaders().set("Content-Type",p.endsWith(".css")?"text/css":p.endsWith(".js")?"text/javascript":(p.endsWith(".jpg")||p.endsWith(".jpeg"))?"image/jpeg":"text/html");
        e.sendResponseHeaders(200,b.length); e.getResponseBody().write(b); e.close();
      }catch(Exception x){send(e,500,"Error");}
    });
    s.createContext("/submit",e->{
      try{ Map<String,String> m=query(e.getRequestURI().getRawQuery());
        Connection c=db();
        if(c!=null){ PreparedStatement ps=c.prepareStatement("INSERT INTO complaints(name,area,problem) VALUES(?,?,?)");
          ps.setString(1,m.getOrDefault("name","")); ps.setString(2,m.getOrDefault("area","")); ps.setString(3,m.getOrDefault("problem",""));
          ps.executeUpdate(); c.close();
        } else { synchronized(mem){ mem.add(new String[]{String.valueOf(nextId++),m.getOrDefault("name",""),m.getOrDefault("area",""),m.getOrDefault("problem",""),"Pending"}); } }
        send(e,200,"Saved");
      }catch(Exception x){send(e,500,"Error saving complaint");}
    });
    s.createContext("/list",e->{
      try{ StringBuilder sb=new StringBuilder(); Connection c=db();
        if(c!=null){ ResultSet rs=c.createStatement().executeQuery("SELECT * FROM complaints ORDER BY id");
          while(rs.next()) sb.append(rs.getInt("id")).append(" - ").append(rs.getString("name")).append(" - ").append(rs.getString("area")).append(" - ").append(rs.getString("problem")).append(" - ").append(rs.getString("status")).append("\n");
          c.close();
        } else for(String[] r:mem) sb.append(String.join(" - ",r)).append("\n");
        send(e,200,sb.length()==0?"No complaints yet":sb.toString());
      }catch(Exception x){send(e,500,"Error loading complaints");}
    });
    s.createContext("/update",e->{
      try{ Map<String,String> m=query(e.getRequestURI().getRawQuery());
        int id=Integer.parseInt(m.getOrDefault("id","0")); String st=m.getOrDefault("status","Pending");
        Connection c=db();
        if(c!=null){ PreparedStatement ps=c.prepareStatement("UPDATE complaints SET status=? WHERE id=?");
          ps.setString(1,st); ps.setInt(2,id); ps.executeUpdate(); c.close();
        } else for(String[] r:mem) if(r[0].equals(String.valueOf(id))) r[4]=st;
        send(e,200,"Updated");
      }catch(Exception x){send(e,500,"Error updating complaint");}
    });
    s.setExecutor(Executors.newCachedThreadPool());
    s.start(); System.out.println("Server: http://localhost:"+port);
  }
}
