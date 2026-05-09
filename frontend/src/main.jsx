import React, {useEffect, useMemo, useState} from 'react';
import { createRoot } from 'react-dom/client';
import { Search, PlusCircle, LogOut, ShieldCheck } from 'lucide-react';
import './styles.css';

const API = import.meta.env.VITE_API_URL || 'http://localhost:8080';
const request = async (path, options={}) => {
  const res = await fetch(`${API}${path}`, {headers:{'Content-Type':'application/json', ...(options.headers||{})}, ...options});
  if(!res.ok && res.status !== 204){ const msg = await res.text(); throw new Error(msg || 'Request failed'); }
  return res.status === 204 ? null : res.json();
};

function App(){
  const [user,setUser] = useState(() => JSON.parse(localStorage.getItem('clf-user') || 'null'));
  const [items,setItems] = useState([]);
  const [claims,setClaims] = useState([]);
  const [tab,setTab] = useState('items');
  const [filters,setFilters] = useState({q:'', type:'', status:'', category:''});
  const [message,setMessage] = useState('');
  const isAdmin = user?.role === 'ADMIN';

  const load = async () => {
    const qs = new URLSearchParams(Object.entries(filters).filter(([,v])=>v)).toString();
    setItems(await request(`/items${qs ? '?' + qs : ''}`));
    if(isAdmin) setClaims(await request('/claims'));
  };
  useEffect(()=>{ if(user) load().catch(e=>setMessage(e.message)); }, [user, isAdmin]);

  if(!user) return <Auth setUser={setUser}/>;
  const stats = {
    total: items.length,
    openFound: items.filter(i=>i.type==='FOUND' && i.status==='OPEN').length,
    pendingClaims: claims.filter(c=>c.status==='PENDING').length,
    claimed: items.filter(i=>i.status==='CLAIMED').length
  };
  return <div>
    <header className="topbar"><div><h1>Campus Lost & Found Portal</h1><p>Java Spring Boot microservices + React JS</p></div><div className="user"><ShieldCheck size={18}/>{user.name} ({user.role})<button onClick={()=>{localStorage.removeItem('clf-user');setUser(null)}}><LogOut size={16}/> Logout</button></div></header>
    <main className="container">
      {message && <div className="alert">{message}</div>}
      <section className="stats"><Card title="Total reports" value={stats.total}/><Card title="Open found items" value={stats.openFound}/><Card title="Pending claims" value={stats.pendingClaims}/><Card title="Claimed items" value={stats.claimed}/></section>
      <nav className="tabs"><button className={tab==='items'?'active':''} onClick={()=>setTab('items')}>Items</button><button className={tab==='report'?'active':''} onClick={()=>setTab('report')}>Report Item</button>{isAdmin && <button className={tab==='claims'?'active':''} onClick={()=>setTab('claims')}>Admin Claims</button>}</nav>
      {tab==='items' && <Items items={items} filters={filters} setFilters={setFilters} load={load} user={user} setMessage={setMessage}/>} 
      {tab==='report' && <ReportForm user={user} after={()=>{setTab('items'); load();}} setMessage={setMessage}/>} 
      {tab==='claims' && <AdminClaims claims={claims} load={load} setMessage={setMessage}/>} 
    </main>
  </div>
}
function Card({title,value}){return <div className="card"><span>{title}</span><strong>{value}</strong></div>}
function Auth({setUser}){
  const [mode,setMode]=useState('login'); const [form,setForm]=useState({name:'',email:'',password:'',role:'STUDENT'}); const [err,setErr]=useState('');
  const submit=async e=>{e.preventDefault(); setErr(''); try{ const path=mode==='login'?'/auth/login':'/auth/signup'; const body=mode==='login'?{email:form.email,password:form.password}:form; const u=await request(path,{method:'POST',body:JSON.stringify(body)}); localStorage.setItem('clf-user',JSON.stringify(u)); setUser(u);}catch(ex){setErr(ex.message)}};
  return <div className="auth"><form onSubmit={submit} className="panel"><h2>{mode==='login'?'Login':'Create Account'}</h2>{err&&<div className="alert">{err}</div>}{mode==='signup'&&<input placeholder="Full name" value={form.name} onChange={e=>setForm({...form,name:e.target.value})}/>}<input placeholder="Email" value={form.email} onChange={e=>setForm({...form,email:e.target.value})}/><input placeholder="Password" type="password" value={form.password} onChange={e=>setForm({...form,password:e.target.value})}/>{mode==='signup'&&<select value={form.role} onChange={e=>setForm({...form,role:e.target.value})}><option>STUDENT</option><option>STAFF</option><option>ADMIN</option></select>}<button>{mode==='login'?'Login':'Signup'}</button><p onClick={()=>setMode(mode==='login'?'signup':'login')} className="link">{mode==='login'?'Need an account? Signup':'Already registered? Login'}</p></form></div>
}
function Items({items,filters,setFilters,load,user,setMessage}){
  const [claim,setClaim]=useState({itemId:null,proofText:''});
  const apply=e=>{e.preventDefault(); load().catch(ex=>setMessage(ex.message));};
  const submitClaim=async e=>{e.preventDefault(); await request('/claims',{method:'POST',body:JSON.stringify({itemId:claim.itemId,proofText:claim.proofText,claimantEmail:user.email,claimantName:user.name})}); setClaim({itemId:null,proofText:''}); setMessage('Claim submitted for admin review.');};
  return <section><form className="filters" onSubmit={apply}><Search size={18}/><input placeholder="Search title, location, description" value={filters.q} onChange={e=>setFilters({...filters,q:e.target.value})}/><select value={filters.type} onChange={e=>setFilters({...filters,type:e.target.value})}><option value="">All types</option><option>LOST</option><option>FOUND</option></select><select value={filters.status} onChange={e=>setFilters({...filters,status:e.target.value})}><option value="">All status</option><option>OPEN</option><option>CLAIMED</option></select><input placeholder="Category" value={filters.category} onChange={e=>setFilters({...filters,category:e.target.value})}/><button>Apply</button></form><div className="grid">{items.map(i=><article className="item" key={i.id}><div className="badges"><span>{i.type}</span><span>{i.status}</span></div><h3>{i.title}</h3><p>{i.description}</p><small>{i.category} • {i.location} • reported by {i.reportedByName}</small>{i.type==='FOUND'&&i.status==='OPEN'&&<button onClick={()=>setClaim({itemId:i.id,proofText:''})}>Claim this item</button>}</article>)}</div>{claim.itemId&&<div className="modal"><form className="panel" onSubmit={submitClaim}><h3>Submit ownership proof</h3><textarea required placeholder="Mention identifying details, serial number, marks, or context." value={claim.proofText} onChange={e=>setClaim({...claim,proofText:e.target.value})}/><button>Submit Claim</button><button type="button" className="secondary" onClick={()=>setClaim({itemId:null,proofText:''})}>Cancel</button></form></div>}</section>
}
function ReportForm({user,after,setMessage}){
  const [f,setF]=useState({title:'',category:'Electronics',description:'',location:'',type:'FOUND'});
  const submit=async e=>{e.preventDefault(); await request('/items',{method:'POST',body:JSON.stringify({...f,reportedByEmail:user.email,reportedByName:user.name})}); setMessage('Item report created.'); after();};
  return <form className="panel wide" onSubmit={submit}><h2><PlusCircle/> Report Lost/Found Item</h2><input required placeholder="Item title" value={f.title} onChange={e=>setF({...f,title:e.target.value})}/><select value={f.type} onChange={e=>setF({...f,type:e.target.value})}><option>FOUND</option><option>LOST</option></select><input required placeholder="Category" value={f.category} onChange={e=>setF({...f,category:e.target.value})}/><input required placeholder="Location" value={f.location} onChange={e=>setF({...f,location:e.target.value})}/><textarea required placeholder="Detailed description" value={f.description} onChange={e=>setF({...f,description:e.target.value})}/><button>Create Report</button></form>
}
function AdminClaims({claims,load,setMessage}){
 const decide=async(id,status)=>{ await request(`/claims/${id}/decision`,{method:'PUT',body:JSON.stringify({status,adminComment: status==='APPROVED'?'Verified by admin':'Insufficient proof'})}); setMessage(`Claim ${status.toLowerCase()}.`); load(); };
 return <div className="grid">{claims.map(c=><article className="item" key={c.id}><div className="badges"><span>Item #{c.itemId}</span><span>{c.status}</span></div><h3>{c.claimantName}</h3><p>{c.proofText}</p><small>{c.claimantEmail}</small>{c.status==='PENDING'&&<div className="row"><button onClick={()=>decide(c.id,'APPROVED')}>Approve</button><button className="danger" onClick={()=>decide(c.id,'REJECTED')}>Reject</button></div>}</article>)}</div>
}
createRoot(document.getElementById('root')).render(<App/>);
