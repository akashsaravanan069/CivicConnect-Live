async function submitComplaint(){
let n=document.getElementById("name").value;
let a=document.getElementById("area").value;
let p=document.getElementById("problem").value;
let r=await fetch(`/submit?name=${encodeURIComponent(n)}&area=${encodeURIComponent(a)}&problem=${encodeURIComponent(p)}`);
alert(await r.text());}
async function showList(){
let r=await fetch("/list");
document.getElementById("list").innerText=await r.text();}
async function updateStatus(){
let id=document.getElementById("cid").value;
let st=document.getElementById("cstatus").value;
let r=await fetch(`/update?id=${id}&status=${encodeURIComponent(st)}`);
alert(await r.text());}