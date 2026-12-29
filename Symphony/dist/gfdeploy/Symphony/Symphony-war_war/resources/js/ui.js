// Symphony - messages, questions and form helpers shown inside the page instead of the dialogs of the browser.
// The texts come from the data- attributes of #ask in template.xhtml, in the language of the visitor.
(function () {
  'use strict';
  var MB = 1024 * 1024, SMALL = ['JPG', 'JPEG', 'PNG', 'GIF', 'WEBP', 'PDF'], dirty = false, onYes = null, onNo = null;
  function box() { return document.getElementById('ask'); }
  function text(key) { return box().getAttribute('data-' + key) || ''; }
  function make(tag, cls, content) {
    var e = document.createElement(tag);
    if (cls) e.className = cls;
    if (content) e.textContent = content;
    return e;
  }

  // ---- Questions -------------------------------------------------------------------------------------------
  // o: title, detail, note, yes, no, danger. "yes" and "no" are functions.
  function open(o, yes, no) {
    var d = box();
    d.querySelector('h2').textContent = o.title;
    fill('.ask-detail', o.detail); fill('.ask-note', o.note);
    var y = d.querySelector('.ask-yes'), n = d.querySelector('.ask-no');
    y.textContent = o.yes; n.textContent = o.no;
    y.className = 'btn ask-yes' + (o.danger ? ' danger' : '');
    onYes = yes; onNo = no || null;
    if (!d.open) d.showModal();
    n.focus();
    function fill(sel, value) { var e = d.querySelector(sel); e.textContent = value || ''; e.hidden = !value; }
  }
  function close(answer) {
    var f = answer ? onYes : onNo; onYes = onNo = null;
    if (box().open) box().close();
    if (f) f();
  }

  // The record that a button works on: the first columns of its row, or the choice made in its form.
  function detail(b) {
    var row = b.closest('table.t tbody tr');
    if (row) return Array.prototype.filter.call(row.cells, function (c) { return !c.querySelector('.btn,input:not([type=hidden]),select') && c.textContent.trim(); })
      .slice(0, 3).map(function (c) { return c.textContent.trim().replace(/\s+/g, ' '); }).join(' \u00b7 ');
    var s = b.form && b.form.querySelector('select');
    return s && s.value && s.selectedIndex > -1 ? s.options[s.selectedIndex].text.trim() : '';
  }

  // onclick="return ask(this, 'question')": the button works only after the answer in the page.
  window.ask = function (b, question) {
    if (b.getAttribute('data-sure')) { b.removeAttribute('data-sure'); return true; }
    var label = (b.value || b.textContent).trim(), danger = b.classList.contains('del');
    open({ title: question, detail: detail(b), note: label.indexOf(text('delete')) === 0 ? text('final') : '', yes: label, no: text(danger ? 'keep' : 'back'), danger: danger },
      function () { b.setAttribute('data-sure', '1'); b.click(); }, function () { b.focus(); });
    return false;
  };

  document.addEventListener('DOMContentLoaded', function () {
    var main = document.querySelector('main'), d = box();
    d.querySelector('.ask-yes').onclick = function () { close(true); };
    d.querySelector('.ask-no').onclick = function () { close(false); };
    d.addEventListener('cancel', function (e) { e.preventDefault(); close(false); });
    d.addEventListener('click', function (e) { if (e.target === d) close(false); });
    // Mistakes are explained by the page, not by the bubbles of the browser.
    document.querySelectorAll('form').forEach(function (f) { f.noValidate = true; });
    messages(main); files(main); passwords(main); bankFields(main); session(); examTimer(); lockExamNavigation();
  });

  // Exam timer uses wall-clock time so background-tab throttling cannot pause the countdown.
  function examTimer() {
    var output = document.querySelector('#fx [data-exam-seconds]');
    if (!output) return;
    var seconds = Number(output.getAttribute('data-exam-seconds')) || 0;
    var deadline = Date.now() + seconds * 1000, submitted = false;
    function tick() {
      var left = Math.max(0, Math.ceil((deadline - Date.now()) / 1000));
      output.textContent = Math.floor(left / 60) + ':' + String(left % 60).padStart(2, '0');
      if (left === 0 && !submitted) {
        submitted = true;
        var expire = document.querySelector('#fx [id$=":expire"]');
        if (expire) expire.click();
      }
    }
    tick(); window.setInterval(tick, 250); document.addEventListener('visibilitychange', tick);
  }

  // Keep Symphony navigation unavailable while an online attempt is active.
  function lockExamNavigation() {
    if (!document.querySelector('form.exam-active')) return;
    document.body.classList.add('exam-in-progress');
    document.querySelectorAll('.topbar, .side, .site-foot').forEach(function (nav) { nav.setAttribute('inert', ''); });
  }

  // ---- Messages --------------------------------------------------------------------------------------------
  // A mistake in a field is written under that field and the first one gets the focus. The result of an action is a
  // short notice in the corner; a mistake that belongs to no field is a line above the content (or in the sign-in form).
  function messages(main) {
    var list = main.querySelector(':scope > ul.msg'), first = null, good = [], bad = [], auth = main.querySelector('.auth');
    main.querySelectorAll('form span.msg').forEach(function (m, i) {
      var field = controlOf(m), words = m.textContent.trim();
      if (!field) { if (words) bad.push(words); m.remove(); return; }
      if (!m.id) m.id = 'fieldError' + i;
      field.setAttribute('aria-invalid', 'true');
      if (words) { m.classList.add('field-error'); field.setAttribute('aria-describedby', m.id); }
      first = first || field;
      field.addEventListener('input', function () { field.removeAttribute('aria-invalid'); field.removeAttribute('aria-describedby'); m.remove(); }, { once: true });
    });
    if (list) {
      Array.prototype.forEach.call(list.children, function (l) { (l.classList.contains('err') ? bad : good).push(l.textContent.trim()); });
      list.remove();
    }
    if (first || bad.length) document.title = text('error') + ': ' + document.title;
    var kept = JSON.parse(sessionStorage.getItem('rowPlace') || 'null');
    sessionStorage.removeItem('rowPlace');
    if (bad.length && auth) {
      var line = make('p', 'field-error form-error', bad.join(' ')), button = auth.querySelector('form .btn');
      line.setAttribute('role', 'alert'); button.before(line);
    } else if (bad.length) main.prepend(notice(bad, true));
    if (good.length && auth) auth.querySelector('h1').after(notice(good, false));
    else if (good.length) toast(notice(good, false), good.join(' ').length);
    // After a button in a long table the reader stays at the same place and the message stays in view.
    if (kept && !first && kept.path === location.pathname && Date.now() - kept.at < 15000 && kept.y > 200) {
      scrollTo(0, kept.y);
      var n = main.querySelector(':scope > .note-bad');
      if (n) { n.classList.add('note-float'); setTimeout(function () { n.classList.remove('note-float'); }, 10000); }
    }
    if (first) { first.focus({ preventScroll: true }); first.scrollIntoView({ block: 'center' }); }
  }
  function notice(words, bad) {
    var note = make('div', 'note ' + (bad ? 'note-bad' : 'note-ok')), body = make('div', 'note-body');
    note.setAttribute('role', bad ? 'alert' : 'status');
    words.forEach(function (w) { body.append(make('p', '', w)); });
    var x = make('button', 'note-close'); x.type = 'button'; x.setAttribute('aria-label', text('close'));
    x.onclick = function () { note.remove(); };
    note.append(body, x);
    return note;
  }
  // A short notice leaves by itself, but not while the reader points at it; a long one waits for the close button.
  function toast(note, length) {
    note.classList.add('toast'); document.body.append(note);
    if (length > 90) return;
    var timer;
    function start() { timer = setTimeout(function () { note.remove(); }, 6000); }
    note.onmouseenter = function () { clearTimeout(timer); }; note.onmouseleave = start;
    start();
  }
  // The control that a field message belongs to: the closest one before it in the same block.
  function controlOf(m) {
    for (var e = m; e && e.tagName !== 'FORM'; e = e.parentElement)
      for (var p = e.previousElementSibling; p; p = p.previousElementSibling) {
        var c = p.matches('input,select,textarea') ? p : Array.prototype.slice.call(p.querySelectorAll('input:not([type=hidden]),select,textarea')).pop();
        if (c) return c;
      }
    return null;
  }

  // ---- Files: the button and the file name are texts of the page -------------------------------------------
  function files(main) {
    main.querySelectorAll('input[type=file]').forEach(function (input) {
      var wrap = make('span', 'file'), button = make('span', 'file-button', text('choose')), name = make('span', 'file-name'), hint = make('span', 'form-hint');
      var kinds = (input.accept || '').split(',').map(function (k) { return k.trim().replace(/^\.|^.*\//, '').toUpperCase(); }).filter(function (k) { return /^\w+$/.test(k); });
      // Pictures and payment proofs may have 5 MB, other files 10 MB (FileStore checks this again).
      var limit = kinds.length && kinds.every(function (k) { return SMALL.indexOf(k) > -1; }) ? 5 : 10;
      input.before(wrap); wrap.append(input, button, name); input.classList.remove('file-input');
      hint.textContent = (kinds.length ? kinds.join(', ') + ' - ' : '') + text('size') + ' ' + limit + ' MB'; if (!(wrap.nextElementSibling && wrap.nextElementSibling.matches('.form-hint'))) wrap.after(hint);
      input.addEventListener('change', show); show();
      function show() {
        var f = input.files[0], big = f && f.size > limit * MB;
        if (big) input.value = '';
        wrap.classList.toggle('has-file', !!f && !big);
        name.textContent = big ? text('big') + ' ' + limit + ' MB' : f ? f.name + ' (' + (f.size < 1048576 ? Math.max(1, Math.round(f.size / 1024)) + ' KB' : (f.size / 1048576).toFixed(1) + ' MB') + ')' : text('nofile');
        name.classList.toggle('field-error', !!big);
      }
    });
  }

  function passwords(main) {
    main.querySelectorAll('input[type=password]').forEach(function (input) {
      var wrap = make('span', 'pw'), b = make('button', 'eye');
      b.type = 'button'; b.title = text('show'); b.setAttribute('aria-label', text('show'));
      var focused = document.activeElement === input;
      input.before(wrap); wrap.append(input, b);
      if (focused) input.focus({ preventScroll: true });
      b.onclick = function () {
        var hidden = input.type === 'password', name = text(hidden ? 'hide' : 'show');
        input.type = hidden ? 'text' : 'password'; b.classList.toggle('eye-open', hidden); b.title = name; b.setAttribute('aria-label', name);
      };
    });
  }

  // The bank is asked only for a demand draft or a cheque.
  function bankFields(main) {
    main.querySelectorAll('.only-bank').forEach(function (f) {
      var method = Array.prototype.filter.call(f.closest('form').querySelectorAll('select'), function (s) { return s.querySelector('option[value=Cash]'); })[0];
      if (!method) return;
      method.addEventListener('change', show); show();
      function show() { f.hidden = method.value === 'Cash'; }
    });
  }

  // ---- Forms: one click sends once; typed work is not lost without a question ------------------------------
  document.addEventListener('submit', function (e) {
    var f = e.target, b = e.submitter;
    if (f.getAttribute('data-busy')) { e.preventDefault(); return; }
    dirty = false;
    f.setAttribute('data-busy', '1');
    if (b) { b.classList.add('is-busy'); b.setAttribute('aria-busy', 'true'); }
    if (b && b.closest('table.t')) sessionStorage.setItem('rowPlace', JSON.stringify({ path: location.pathname, y: scrollY, at: Date.now() }));
    // A download leaves the page open, so the form is released again.
    setTimeout(function () { release(f, b); }, 4000);
  });
  function release(f, b) { f.removeAttribute('data-busy'); if (b) { b.classList.remove('is-busy'); b.removeAttribute('aria-busy'); } }
  window.addEventListener('pageshow', function (e) {
    if (e.persisted) document.querySelectorAll('form[data-busy]').forEach(function (f) { release(f, f.querySelector('.is-busy')); });
  });
  ['input', 'change'].forEach(function (kind) {
    document.addEventListener(kind, function (e) {
      var t = e.target;
      if (e.isTrusted && t.closest('main') && (t.matches('textarea,input[type=file]') || t.closest('.editor,table.t'))) dirty = true;
    });
  });
  document.addEventListener('click', function (e) {
    var a = e.target.closest('a');
    if (!dirty || !a || e.ctrlKey || e.metaKey || e.shiftKey || a.target === '_blank' || a.hasAttribute('download') || a.closest('.note')) return;
    var href = a.getAttribute('href') || '';
    if (href.charAt(0) === '#' && !a.classList.contains('logout')) return;
    e.preventDefault(); e.stopImmediatePropagation();
    open({ title: text('leave'), note: text('lost'), yes: text('leaveyes'), no: text('stay'), danger: true }, function () { dirty = false; a.click(); }, function () { a.focus(); });
  }, true);

  // ---- Session: a warning two minutes before the automatic log-out -----------------------------------------
  function session() {
    var seconds = Number(text('session')), warned = false, over = false;
    if (!seconds) return;
    localStorage.setItem('lastSeen', Date.now());
    setInterval(function () {
      var left = seconds - (Date.now() - Number(localStorage.getItem('lastSeen'))) / 1000;
      if (left > 120) { if (warned) { warned = false; close(false); } return; }
      if (left > 0 && !warned) {
        warned = true;
        open({ title: text('ending'), note: text('endingnote'), yes: text('stayin'), no: text('close') }, renew);
      } else if (left <= 0 && !over) {
        over = true;
        open({ title: text('ended'), note: text('endednote'), yes: text('login'), no: text('close') }, function () { dirty = false; location.reload(); });
      }
    }, 5000);
    function renew() {
      fetch(text('ping'), { credentials: 'same-origin' }).then(function (r) {
        if (r.ok && !r.redirected) { warned = false; localStorage.setItem('lastSeen', Date.now()); }
      });
    }
  }
})();
