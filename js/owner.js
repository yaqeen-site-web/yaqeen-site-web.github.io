// Header QR: tap the small QR box to enlarge it (opens the WhatsApp chat QR)
(function(){var b=document.getElementById('qrb');if(!b)return;
var ov=document.createElement('div');ov.id='qrov';ov.innerHTML='<div class="qrm"><button type="button" class="qrx" aria-label="close">\u00d7</button>'+b.innerHTML+'<a href="https://wa.me/201273474911" target="_blank" rel="noopener">\u0627\u0641\u062a\u062d \u0645\u062d\u0627\u062f\u062b\u0629 \u0648\u0627\u062a\u0633\u0627\u0628</a></div>';
document.body.appendChild(ov);
function cl(){ov.classList.remove('on')}
b.addEventListener('click',function(){ov.classList.add('on')});
ov.addEventListener('click',function(e){if(e.target===ov||e.target.className==='qrx')cl()});
document.addEventListener('keydown',function(e){if(e.key==='Escape')cl()});
})();
