function startTimer(seconds) {
    let remaining = seconds;
    const el = document.getElementById('timer');
    function fmt(s) {
        const m = Math.floor(s/60).toString().padStart(2,'0');
        const sec = (s%60).toString().padStart(2,'0');
        return m + ':' + sec;
    }
    el.textContent = fmt(remaining);
    const iv = setInterval(()=>{
        remaining -= 1;
        if (remaining <= 0) {
            clearInterval(iv);
            // auto-submit
            document.getElementById('examForm').submit();
            return;
        }
        el.textContent = fmt(remaining);
    }, 1000);
}

// disable copy/paste
window.addEventListener('copy', (e)=>e.preventDefault());
window.addEventListener('paste', (e)=>e.preventDefault());
window.addEventListener('cut', (e)=>e.preventDefault());

// prevent F5 / reload
window.addEventListener('keydown', function(e){
    if ((e.key === 'F5') || (e.ctrlKey && e.key === 'r')) {
        e.preventDefault();
    }
});
