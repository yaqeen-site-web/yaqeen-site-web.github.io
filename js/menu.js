(function(){var mb=document.getElementById('mb'),sp=document.getElementById('sp'),ov=document.getElementById('ov'),x=document.getElementById('spx');
function op(v){sp.classList.toggle('open',v);ov.classList.toggle('open',v);mb.setAttribute('aria-expanded',v);sp.setAttribute('aria-hidden',!v);document.body.classList.toggle('lock',v);if(v)x.focus();else mb.focus()}
mb.addEventListener('click',function(){op(!sp.classList.contains('open'))});x.addEventListener('click',function(){op(false)});ov.addEventListener('click',function(){op(false)});
document.addEventListener('keydown',function(e){if(e.key==='Escape'&&sp.classList.contains('open'))op(false)});
sp.addEventListener('click',function(e){if(e.target.closest('a'))op(false)});
})();
