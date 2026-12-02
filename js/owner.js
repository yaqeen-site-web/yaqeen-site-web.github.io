// Header QR: tap the small QR box to enlarge it (opens the WhatsApp chat QR)
(function(){var b=document.getElementById('qrb');if(!b)return;
var ov=document.createElement('div');ov.id='qrov';ov.innerHTML='<div class="qrm"><button type="button" class="qrx" aria-label="close">\u00d7</button>'+b.innerHTML+'<a href="https://wa.me/201273474911" target="_blank" rel="noopener">Scan or tap to chat on WhatsApp</a></div>';
document.body.appendChild(ov);
function cl(){ov.classList.remove('on')}
b.addEventListener('click',function(){ov.classList.add('on')});
ov.addEventListener('click',function(e){if(e.target===ov||e.target.className==='qrx')cl()});
document.addEventListener('keydown',function(e){if(e.key==='Escape')cl()});
})();
