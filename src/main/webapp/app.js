const api = 'api/tasks';
const $ = id => document.getElementById(id);
let tasks = [];
const modal = $('modal');
function message(text,error=false){$('message').textContent=text;$('message').className=error?'error':'';};
async function request(url,options={}) {
  const response=await fetch(url,{headers:{'Content-Type':'application/json'},...options});
  const data=await response.json().catch(()=>({}));
  if(!response.ok) throw new Error(data.error||'Request failed');
  return data;
}
async function loadTasks(){
  try{
    const params=new URLSearchParams();
    if($('search').value.trim()) params.set('search',$('search').value.trim());
    if($('statusFilter').value) params.set('status',$('statusFilter').value);
    if($('priorityFilter').value) params.set('priority',$('priorityFilter').value);
    tasks=await request(api+'?'+params.toString()); render(); message('');
  }catch(e){message(e.message,true);}
}
function render(){
  $('total').textContent=tasks.length;
  $('pending').textContent=tasks.filter(t=>t.status==='Pending').length;
  $('progress').textContent=tasks.filter(t=>t.status==='In Progress').length;
  $('completed').textContent=tasks.filter(t=>t.status==='Completed').length;
  const list=$('taskList'); list.innerHTML='';
  if(!tasks.length){list.innerHTML='<div class="empty">No tasks found. Add your first task!</div>';return;}
  tasks.forEach(t=>{
    const card=document.createElement('article');card.className='task-card';
    const info=document.createElement('div');
    const h=document.createElement('h3');h.textContent=t.title;
    const p=document.createElement('p');p.textContent=t.description||'No description';
    const meta=document.createElement('div');meta.className='meta';
    [t.status,t.priority+' priority','Due: '+t.dueDate].forEach((v,i)=>{const s=document.createElement('span');s.className='pill '+(i===1?t.priority.toLowerCase():'');s.textContent=v;meta.appendChild(s);});
    info.append(h,p,meta);
    const actions=document.createElement('div');actions.className='task-actions';
    const edit=document.createElement('button');edit.textContent='Edit';edit.onclick=()=>openForm(t);
    const del=document.createElement('button');del.textContent='Delete';del.onclick=()=>deleteTask(t.id);
    actions.append(edit,del);card.append(info,actions);list.appendChild(card);
  });
}
function openForm(t=null){
  $('taskForm').reset();$('taskId').value=t?.id||'';
  $('formTitle').textContent=t?'Edit task':'Add task';
  if(t){$('title').value=t.title;$('description').value=t.description||'';$('status').value=t.status;$('priority').value=t.priority;$('dueDate').value=t.dueDate;}
  else $('dueDate').value=new Date().toISOString().slice(0,10);
  modal.classList.remove('hidden');$('title').focus();
}
function closeForm(){modal.classList.add('hidden');}
async function saveTask(e){
  e.preventDefault();
  const id=$('taskId').value;
  const task={title:$('title').value.trim(),description:$('description').value.trim(),status:$('status').value,priority:$('priority').value,dueDate:$('dueDate').value};
  if(!task.title||!task.dueDate){message('Title and due date are required.',true);return;}
  try{await request(id?api+'/'+id:api,{method:id?'PUT':'POST',body:JSON.stringify(task)});closeForm();message(id?'Task updated successfully':'Task created successfully');await loadTasks();}
  catch(e){message(e.message,true);}
}
async function deleteTask(id){
  if(!confirm('Are you sure you want to delete this task?'))return;
  try{await request(api+'/'+id,{method:'DELETE'});message('Task deleted successfully');await loadTasks();}
  catch(e){message(e.message,true);}
}
$('addBtn').onclick=()=>openForm();$('closeBtn').onclick=closeForm;$('cancelBtn').onclick=closeForm;
$('taskForm').onsubmit=saveTask;
$('search').addEventListener('input',()=>loadTasks());
$('statusFilter').onchange=loadTasks;$('priorityFilter').onchange=loadTasks;
loadTasks();