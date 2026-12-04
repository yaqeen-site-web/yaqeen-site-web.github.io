(function(){
var rm=window.matchMedia('(prefers-reduced-motion: reduce)').matches;
var h1=document.querySelector('.hero h1');
if(h1&&!rm){var w=h1.textContent.split(' ');h1.innerHTML=w.map(function(x,i){return '<span class="w"><span style="transition-delay:'+(i*70+150)+'ms">'+x+'</span></span>'}).join(' ');}
setTimeout(function(){document.body.classList.add('ready')},60);
var io=new IntersectionObserver(function(es){es.forEach(function(e){if(e.isIntersecting){e.target.classList.add('in');io.unobserve(e.target)}})},{threshold:.12,rootMargin:'0px 0px -6% 0px'});
function watch(){document.querySelectorAll('.rv:not(.seen),.p:not(.seen)').forEach(function(el,i){el.classList.add('seen');el.style.setProperty('--d',(i%6)*70+'ms');if(!el.classList.contains('p'))el.classList.add('rv');else el.classList.add('rv');io.observe(el)})}
document.querySelectorAll('section h2,.card,.strip,.hin p,.hin .btn').forEach(function(e){e.classList.add('rv')});
watch();
new MutationObserver(watch).observe(document.getElementById('grid'),{childList:true});
var hd=document.querySelector('header');
function sc(){var y=window.scrollY||0;hd.classList.toggle('scrolled',y>30);document.documentElement.style.setProperty('--sy',y)}
window.addEventListener('scroll',sc,{passive:true});sc();
var hero=document.querySelector('.hero');
hero.addEventListener('pointermove',function(e){var r=hero.getBoundingClientRect();hero.style.setProperty('--mx',(e.clientX-r.left)+'px');hero.style.setProperty('--my',(e.clientY-r.top)+'px');hero.style.setProperty('--px',((e.clientX-r.left)/r.width-.5).toFixed(3));hero.style.setProperty('--py',((e.clientY-r.top)/r.height-.5).toFixed(3))});
document.getElementById('grid').addEventListener('pointermove',function(e){var c=e.target.closest&&e.target.closest('.p');if(!c)return;var r=c.getBoundingClientRect();c.style.setProperty('--cx',(e.clientX-r.left)+'px');c.style.setProperty('--cy',(e.clientY-r.top)+'px');c.style.setProperty('--tx',(((e.clientX-r.left)/r.width-.5)*6).toFixed(2)+'deg');c.style.setProperty('--ty',(((e.clientY-r.top)/r.height-.5)*-6).toFixed(2)+'deg')});
document.querySelectorAll('a[href^="#"]').forEach(function(a){a.addEventListener('click',function(e){var hh=a.getAttribute('href');if(!hh||hh.length<2)return;var t=document.querySelector(hh);if(t){e.preventDefault();t.scrollIntoView({behavior:rm?'auto':'smooth',block:'start'})}})});
})();
