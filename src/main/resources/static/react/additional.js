(function(){
  const {h,icon,Sidebar,Topbar,fetchJson,Loading,ErrorState}=window.QuadLingoUI;
  const {useEffect,useState}=React;
  const routes={sentence:'/api/sentence-practice',assistant:'/api/assistant',placement:'/api/placement',leaderboard:'/api/leaderboard',certificate:'/api/certificate'};
  const path=location.pathname;
  const page=path==='/sentence-practice'?'sentence':path==='/assistant'?'assistant':path==='/placement'?'placement':path==='/leaderboard'?'leaderboard':'certificate';
  function App(){
    const [data,setData]=useState(null),[error,setError]=useState(''),[notice,setNotice]=useState(''),[busy,setBusy]=useState(false),[answer,setAnswer]=useState(''),[used,setUsed]=useState([]),[result,setResult]=useState(null),[tutorAnswer,setTutorAnswer]=useState(''),[answers,setAnswers]=useState({});
    const [level,setLevel]=useState(new URLSearchParams(location.search).get('level')||'');
    function load(){let url=routes[page];if(page==='sentence'){if(level)url+='?level='+encodeURIComponent(level);setUsed([]);setAnswer('');setResult(null);}setError('');fetchJson(url).then(setData).catch(e=>setError(e.message));}
    useEffect(()=>{load();},[]);
    function post(url,body){setBusy(true);return fetchJson(url,{method:'POST',headers:{'Content-Type':'application/json','X-CSRF-TOKEN':data?.csrfToken||''},body:JSON.stringify(body)}).catch(e=>{setNotice(e.message);return null;}).finally(()=>setBusy(false));}
    if(error)return h(ErrorState,{message:error,retry:load});if(!data)return h(Loading);
    const learnerName=data.name||'Learner';
    function intro(kicker,title,copy){return h('section',{className:'page-intro'},h('p',{className:'eyebrow'},kicker),h('h1',null,title),h('p',null,copy));}
    function panel(children){return h('section',{className:'learning-panel extra-panel'},children);}
    let view;
    if(page==='sentence'){
      const exercise=data.exercise;
      view=h(React.Fragment,null,intro('Sentence Builder','Build a Kazakh sentence','Use the word tiles to make the Kazakh sentence that matches the English prompt.'),h('div',{className:'extra-toolbar'},h('label',null,'Level ',h('select',{value:level,onChange:e=>{setLevel(e.target.value);setUsed([]);setResult(null);fetchJson(routes.sentence+(e.target.value?'?level='+e.target.value:'')).then(setData).catch(x=>setNotice(x.message));}},h('option',{value:''},'All levels'),...['A1','A2','B1','B2','C1'].map(v=>h('option',{key:v,value:v},v)))),h('button',{className:'button-light',onClick:load},'New sentence')),notice&&h('p',{className:'error-message'},notice),!data.available?panel(h(React.Fragment,null,h('h2',null,'No exercises available'),h('p',null,'Sentence practice will appear when exercises are added to the course.'))):panel(h(React.Fragment,null,h('span',{className:'level-tag'},exercise.level+' · '+exercise.topic),h('h2',{className:'sentence-prompt'},exercise.englishPrompt),h('p',{className:'muted-copy'},'Tap the Kazakh words in the correct order.'),h('div',{className:'sentence-tiles'},...data.tokens.map((token,i)=>h('button',{type:'button',key:i,className:'sentence-tile',disabled:used.includes(i),onClick:()=>{setUsed(a=>[...a,i]);setAnswer(a=>[...a,token]);setResult(null);}},token))),h('div',{className:'sentence-answer'},answer.length?answer.join(' '):'Your sentence will appear here.'),h('div',{className:'extra-actions'},h('button',{className:'button-blue',disabled:busy||!answer.length,onClick:()=>post('/api/sentence-practice/check',{exerciseId:exercise.id,answer:answer.join(' ')}).then(r=>r&&setResult(r))},'Check sentence'),h('button',{className:'button-light',onClick:()=>{setAnswer('');setUsed([]);setResult(null);}},'Clear words'),h('button',{className:'button-light',onClick:load},'Next sentence')),result&&h('div',{className:result.correct?'status-message':'error-message'},h('strong',null,result.correct?'Correct! Great work.':'Not quite. Here is the correct sentence:'),h('p',null,'Kazakh: '+result.expected),h('p',null,'English: '+exercise.englishPrompt)))));
    }else if(page==='assistant'){
      view=h(React.Fragment,null,intro('AI tutor','Ask the Kazakh tutor','Ask about vocabulary, grammar, or pronunciation. The tutor explains in simple English with Kazakh examples.'),panel(h(React.Fragment,null,h('p',{className:'privacy-note'},'Your question is sent to OpenAI to generate an answer. Do not enter passwords or private information.'),h('form',{className:'tutor-form',onSubmit:e=>{e.preventDefault();const form=e.currentTarget;const question=form.question.value;setNotice('');post('/api/assistant/ask',{question}).then(r=>{if(r){setTutorAnswer(r.answer);form.question.value='';}});}},h('label',{htmlFor:'tutor-question'},'Your question'),h('textarea',{id:'tutor-question',name:'question',maxLength:1000,required:true,placeholder:"For example: How do I say 'Good morning' in Kazakh?"}),h('button',{className:'button-blue',disabled:busy},busy?'Thinking…':'Ask the tutor')),notice&&h('p',{className:'error-message'},notice),tutorAnswer&&h('section',{className:'tutor-answer'},h('h2',null,'Answer'),h('p',null,tutorAnswer)))));
    }else if(page==='placement'){
      const q=data.questions||[];view=result?h(React.Fragment,null,intro('Level test result','Your suggested starting level',"This recommendation is based on your answers. You can retake the test any time."),panel(h(React.Fragment,null,h('div',{className:'placement-level'},result.level),h('p',{className:'placement-score'},result.score+' / '+result.total+' correct answers'),h('div',{className:'extra-actions'},h('a',{className:'button-blue',href:'/vocabulary?level='+result.level},'Study words at this level'),h('button',{className:'button-light',onClick:()=>{setResult(null);setData(d=>({...d,recommendedLevel:result.level,placementScore:result.score}));setAnswers({});}},'Retake the test'))))):h(React.Fragment,null,intro('Find your level','Kazakh Level Test','Answer the questions to get a suggested starting level from A1 to B2. You can retake the test later.'),data.recommendedLevel&&panel(h(React.Fragment,null,h('strong',null,'Current suggested level: '+data.recommendedLevel),h('p',{className:'muted-copy'},'Latest score: '+data.placementScore+' / '+q.length))),notice&&h('p',{className:'error-message'},notice),h('form',{className:'placement-form',onSubmit:e=>{e.preventDefault();post('/api/placement/submit',{answers}).then(setResult);}},...q.map(question=>h('fieldset',{className:'placement-question',key:question.id},h('legend',null,question.order+'. '+question.prompt),...question.options.map((option,i)=>h('label',{className:'placement-option',key:i},h('input',{type:'radio',name:'answer_'+question.id,required:true,value:String(i+1),checked:answers['answer_'+question.id]===String(i+1),onChange:()=>setAnswers(a=>({...a,['answer_'+question.id]:String(i+1)}))}),option)))),h('button',{className:'button-blue',disabled:busy||!q.length},'See my level')));
    }else if(page==='leaderboard'){
      view=h(React.Fragment,null,intro('Your journey','Leaderboard','See how learners are progressing through their Kazakh practice.'),panel((data.players||[]).length?h('div',{className:'leaderboard-list'},...data.players.map(p=>h('article',{className:'leaderboard-row '+(p.you?'current-player':''),key:p.rank},h('span',{className:'leader-rank'},p.rank<=3?['🥇','🥈','🥉'][p.rank-1]:'#'+p.rank),h('span',{className:'leader-person'},h('strong',null,p.name+(p.you?' · You':'')),h('small',null,'Level '+p.level)),h('strong',{className:'leader-score'},p.score+' pts')))):h('p',{className:'muted-copy'},'No scores yet. Complete a quiz or play a mini-game to join the leaderboard.')));
    }else{
      const certificateBody = data.eligible
        ? panel(h('section',{className:'certificate-preview'},
            h('p',{className:'eyebrow'},'QUADLINGO CERTIFICATE'),
            h('h2',null,'Certificate of Completion'),
            h('p',null,'This certificate is awarded to'),
            h('strong',{className:'certificate-name'},data.name),
            h('p',null,'for completing all quizzes in the QuadLingo Kazakh learning course.'),
            h('p',{className:'muted-copy'},'Completed on '+data.issuedOn),
            h('button',{className:'button-blue print-button',onClick:()=>window.print()},'Print / Save as PDF')))
        : h(React.Fragment,null,
            panel(h(React.Fragment,null,
              h('h2',null,'Certificate not unlocked yet'),
              h('p',null,'Complete every course quiz to receive your certificate.'),
              h('strong',{className:'placement-score'},data.completedQuizzes+' of '+data.totalQuizzes+' quizzes completed'))),
            panel(h(React.Fragment,null,
              h('h2',null,'Quizzes left to complete'),
              data.unfinishedQuizzes.length
                ? h('div',{className:'unfinished-list'},...data.unfinishedQuizzes.map(q=>h('article',{className:'unfinished-item',key:q.id},
                    h('span',null,h('strong',null,q.title),h('small',null,q.lessonTitle)),
                    h('a',{className:'button-blue',href:'/learn/quiz/take?id='+q.id},'Take quiz'))))
                : h('p',{className:'muted-copy'},'All quizzes are complete. Your certificate is ready.'))));
      view=h(React.Fragment,null,
        intro('Course certificate','Your learning milestone','Complete every course quiz to unlock and print your QuadLingo certificate.'),
        certificateBody);
    }
    const active={sentence:'sentences',assistant:'assistant',placement:'placement',leaderboard:'leaderboard',certificate:'progress'}[page];
    return h('div',{className:'app-layout'},h(Sidebar,{active,learnerName,level:data.recommendedLevel||'',csrfToken:data.csrfToken}),h('main',{className:'main-content'},h(Topbar,{data}),h('div',{className:'remaining-page'},view)));
  }
  ReactDOM.createRoot(document.getElementById('root')).render(h(App));
})();
