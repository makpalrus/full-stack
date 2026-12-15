(function(){
  const {h,icon,Sidebar,Topbar,fetchJson,Loading,ErrorState}=window.QuadLingoUI;
  const {useEffect,useState}=React;
  const blankQuestion=()=>({text:'',option1:'',option2:'',option3:'',option4:'',correctOption:1});
  function App(){
    const [data,setData]=useState(null),[error,setError]=useState(''),[notice,setNotice]=useState(''),[busy,setBusy]=useState(false),[lessonForm,setLessonForm]=useState(null),[quizForm,setQuizForm]=useState(null);
    function load(){setError('');fetchJson('/api/admin/learning').then(setData).catch(e=>setError(e.message));}
    useEffect(()=>{load();},[]);
    function request(url,method,body){setBusy(true);return fetchJson(url,{method,headers:{'Content-Type':'application/json','X-CSRF-TOKEN':data?.csrfToken||''},body:body===undefined?undefined:JSON.stringify(body)}).then(result=>{if(result.lessons)setData(result);setNotice('Changes saved.');return result;}).catch(e=>{setNotice(e.message);return null;}).finally(()=>setBusy(false));}
    if(error)return h(ErrorState,{message:error,retry:load});if(!data)return h(Loading);
    function editLesson(lesson){setLessonForm(lesson?{id:lesson.id,title:lesson.title,description:lesson.description,content:lesson.content}:{title:'',description:'',content:''});setQuizForm(null);}
    function startQuiz(lessonId){setQuizForm({id:null,lessonId,title:'',questions:[blankQuestion()]});setLessonForm(null);}
    function openQuiz(id){setBusy(true);fetchJson('/api/admin/learning/quizzes/'+id).then(q=>{setQuizForm(q);setLessonForm(null);}).catch(e=>setNotice(e.message)).finally(()=>setBusy(false));}
    function saveLesson(e){e.preventDefault();const url=lessonForm.id?'/api/admin/learning/lessons/'+lessonForm.id:'/api/admin/learning/lessons';const method=lessonForm.id?'PUT':'POST';request(url,method,lessonForm).then(r=>{if(r&&r.lessons)setLessonForm(null);});}
    function saveQuiz(e){e.preventDefault();const url=quizForm.id?'/api/admin/learning/quizzes/'+quizForm.id:'/api/admin/learning/lessons/'+quizForm.lessonId+'/quizzes';const method=quizForm.id?'PUT':'POST';request(url,method,quizForm).then(r=>{if(r&&r.lessons)setQuizForm(null);});}
    function updateQuestion(index,field,value){setQuizForm(current=>({...current,questions:current.questions.map((q,i)=>i===index?{...q,[field]:value}:q)}));}
    const lessons=data.lessons||[];
    function quizCards(lesson){return (lesson.quizzes||[]).map(quiz=>h('div',{className:'admin-quiz-row',key:quiz.id},
      h('span',null,h('strong',null,quiz.title),h('small',null,quiz.questionCount+' questions')),
      h('div',{className:'extra-actions'},
        h('button',{className:'button-light',onClick:()=>openQuiz(quiz.id)},'Edit quiz'),
        h('button',{className:'button-danger',onClick:()=>{if(confirm('Delete this quiz and its questions?'))request('/api/admin/learning/quizzes/'+quiz.id,'DELETE');}},'Delete'))));}
    const lessonCards=lessons.map(lesson=>h('article',{className:'learning-panel admin-course-card',key:lesson.id},
      h('div',{className:'admin-course-head'},
        h('div',null,h('span',{className:'level-tag'},'Lesson '+lesson.id),h('h2',null,lesson.title),h('p',{className:'course-description'},lesson.description)),
        h('div',{className:'extra-actions'},
          h('button',{className:'button-light',onClick:()=>editLesson(lesson)},'Edit'),
          h('button',{className:'button-danger',onClick:()=>{if(confirm('Delete this lesson and its quizzes?'))request('/api/admin/learning/lessons/'+lesson.id,'DELETE');}},'Delete'))),
      h('div',{className:'admin-quiz-list'},...quizCards(lesson)),
      h('button',{className:'text-link admin-add-quiz',onClick:()=>startQuiz(lesson.id)},'+ Add quiz')));
    const lessonEditor=lessonForm&&h('form',{className:'learning-panel admin-editor',onSubmit:saveLesson},
      h('h2',null,lessonForm.id?'Edit lesson':'New lesson'),
      h('label',null,'Title',h('input',{required:true,value:lessonForm.title,onChange:e=>setLessonForm({...lessonForm,title:e.target.value})})),
      h('label',null,'Short description',h('textarea',{required:true,value:lessonForm.description,onChange:e=>setLessonForm({...lessonForm,description:e.target.value})})),
      h('label',null,'Lesson content',h('textarea',{required:true,className:'lesson-body-input',value:lessonForm.content,onChange:e=>setLessonForm({...lessonForm,content:e.target.value})})),
      h('div',{className:'extra-actions'},h('button',{className:'button-blue',disabled:busy},busy?'Saving…':'Save lesson'),h('button',{type:'button',className:'button-light',onClick:()=>setLessonForm(null)},'Cancel')));
    const questionEditor=quizForm&&h('form',{className:'learning-panel admin-editor',onSubmit:saveQuiz},
      h('h2',null,quizForm.id?'Edit quiz':'New quiz'),
      h('label',null,'Quiz title',h('input',{required:true,value:quizForm.title,onChange:e=>setQuizForm({...quizForm,title:e.target.value})})),
      h('div',{className:'admin-question-editor'},...quizForm.questions.map((q,index)=>h('fieldset',{className:'admin-question-card',key:q.id||index},
        h('legend',null,'Question '+(index+1)),
        h('label',null,'Question text',h('input',{required:true,value:q.text,onChange:e=>updateQuestion(index,'text',e.target.value)})),
        ...['option1','option2','option3','option4'].map((field,optionIndex)=>h('label',{className:'admin-option-field',key:field},
          'Option '+(optionIndex+1),
          h('input',{required:true,value:q[field],onChange:e=>updateQuestion(index,field,e.target.value)}),
          h('input',{type:'radio',name:'correct-'+index,checked:q.correctOption===optionIndex+1,onChange:()=>updateQuestion(index,'correctOption',optionIndex+1),'aria-label':'Mark option '+(optionIndex+1)+' correct'}))),
        h('button',{type:'button',className:'text-button',onClick:()=>setQuizForm(current=>({...current,questions:current.questions.filter((_,i)=>i!==index)}))},'Remove question')))),
      h('div',{className:'extra-actions'},
        h('button',{type:'button',className:'button-light',onClick:()=>setQuizForm(current=>({...current,questions:[...current.questions,blankQuestion()]}))},'Add question'),
        h('button',{className:'button-blue',disabled:busy||!quizForm.questions.length},busy?'Saving…':'Save quiz'),
        h('button',{type:'button',className:'button-light',onClick:()=>setQuizForm(null)},'Cancel')));
    const content=h(React.Fragment,null,
      h('section',{className:'page-intro'},h('p',{className:'eyebrow'},'Administrator'),h('h1',null,'Course content'),h('p',null,'Create and maintain lessons, quizzes, and answer choices for Kazakh learners.')),
      notice&&h('p',{className:notice==='Changes saved.'?'status-message':'error-message'},notice),
      h('div',{className:'admin-content-toolbar'},h('p',{className:'muted-copy'},lessons.length+' lessons in the course'),h('button',{className:'button-blue',onClick:()=>editLesson(null)},'Add lesson')),
      lessonEditor,questionEditor,h('div',{className:'admin-course-list'},...lessonCards));
    return h('div',{className:'app-layout'},h(Sidebar,{active:'admin-learning',learnerName:'Administrator',isAdmin:true,csrfToken:data.csrfToken}),h('main',{className:'main-content'},h(Topbar,{data}),h('div',{className:'remaining-page'},content)));
  }
  ReactDOM.createRoot(document.getElementById('root')).render(h(App));
})();
