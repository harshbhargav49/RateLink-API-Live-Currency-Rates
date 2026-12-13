/** The landing page, kept inside Java so the project needs no other file. Needs Java 15+ (text block). */
public class Page {
    static final String HTML = """
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Mudra | Live Currency Converter</title>
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Fraunces:ital,opsz,wght@0,9..144,600;0,9..144,700;1,9..144,600&family=Inter:wght@400;500;600&display=swap" rel="stylesheet">
<style>
  :root {
    --ink: #14172e;
    --ink-2: #23284d;
    --soft: #5a5f82;
    --paper: #fff9ee;
    --card: #ffffff;
    --line: #eadfc8;
    --saffron: #f2930d;
    --saffron-d: #b86800;
    --peach: #ffe2b8;
    --green: #17825a;
    --serif: "Fraunces", Georgia, "Times New Roman", serif;
    --sans: "Inter", "Segoe UI", system-ui, -apple-system, Arial, sans-serif;
  }
  * { box-sizing: border-box; margin: 0; padding: 0; }
  html { scroll-behavior: smooth; }
  body { font-family: var(--sans); background: var(--paper); color: var(--ink); line-height: 1.6; overflow-x: hidden; }
  a { color: inherit; text-decoration: none; }
  h1, h2, h3, .brand { font-family: var(--serif); letter-spacing: -0.015em; }
  .wrap { max-width: 1120px; margin: 0 auto; padding: 0 24px; position: relative; }

  /* ---------- hero backdrop ---------- */
  .stage { position: relative; background:
      radial-gradient(900px 480px at 85% -10%, #ffd9a0 0%, rgba(255,217,160,0) 70%),
      radial-gradient(700px 420px at -5% 30%, #ffe9c9 0%, rgba(255,233,201,0) 70%),
      var(--paper); }
  .stage::before { content: ""; position: absolute; inset: 0; pointer-events: none; opacity: .5;
      background-image: radial-gradient(rgba(20,23,46,.09) 1px, transparent 1.2px); background-size: 26px 26px;
      -webkit-mask-image: linear-gradient(#000 0%, transparent 85%); mask-image: linear-gradient(#000 0%, transparent 85%); }

  nav { display: flex; align-items: center; justify-content: space-between; padding: 22px 0; position: relative; }
  .brand { font-size: 27px; font-weight: 700; display: flex; align-items: center; gap: 11px; }
  .brand i { width: 38px; height: 38px; border-radius: 12px; background: linear-gradient(145deg, #ffb237, #e57d00); color: #fff; display: grid; place-items: center; font-style: normal; font-size: 21px; box-shadow: 0 8px 18px -8px rgba(229,125,0,.8); transform: rotate(-6deg); }
  nav ul { display: flex; gap: 6px; list-style: none; background: rgba(255,255,255,.7); border: 1px solid var(--line); border-radius: 999px; padding: 5px; backdrop-filter: blur(6px); }
  nav ul a { display: block; padding: 8px 18px; border-radius: 999px; font-size: 14.5px; font-weight: 500; color: var(--soft); transition: .2s; }
  nav ul a:hover { background: var(--ink); color: #fff; }
  .status { font-size: 13px; font-weight: 500; padding: 8px 14px; border-radius: 999px; background: #fff; border: 1px solid var(--line); display: flex; align-items: center; gap: 9px; }
  .dot { width: 9px; height: 9px; border-radius: 50%; background: #aaa; }
  .dot.live { background: var(--green); animation: pulse 2s infinite; }
  .dot.backup { background: var(--saffron); }
  @keyframes pulse { 0% { box-shadow: 0 0 0 0 rgba(23,130,90,.5); } 70% { box-shadow: 0 0 0 9px rgba(23,130,90,0); } 100% { box-shadow: 0 0 0 0 rgba(23,130,90,0); } }

  .hero { display: grid; grid-template-columns: 1.02fr 1fr; gap: 56px; align-items: center; padding: 40px 0 84px; position: relative; }
  .chip { display: inline-flex; align-items: center; gap: 8px; font-size: 12.5px; letter-spacing: .12em; text-transform: uppercase; font-weight: 600; color: var(--saffron-d); background: #fff; border: 1px solid var(--line); padding: 7px 14px; border-radius: 999px; margin-bottom: 20px; }
  .hero h1 { font-size: clamp(42px, 5.6vw, 68px); line-height: 1.02; font-weight: 700; margin-bottom: 20px; }
  .hero h1 em { font-style: italic; color: var(--saffron); position: relative; white-space: nowrap; }
  .hero h1 em::after { content: ""; position: absolute; left: 0; right: 0; bottom: 4px; height: 10px; background: var(--peach); z-index: -1; border-radius: 4px; }
  .lead { font-size: 18.5px; color: var(--soft); max-width: 470px; margin-bottom: 28px; }
  .btns { display: flex; gap: 12px; flex-wrap: wrap; margin-bottom: 34px; }
  .btn { display: inline-flex; align-items: center; gap: 8px; padding: 14px 26px; border-radius: 12px; font-weight: 600; font-size: 15.5px; transition: .2s; }
  .btn.solid { background: var(--ink); color: #fff; box-shadow: 0 14px 26px -14px rgba(20,23,46,.8); }
  .btn.solid:hover { transform: translateY(-2px); background: var(--ink-2); }
  .btn.ghost { border: 1.6px solid var(--ink); }
  .btn.ghost:hover { background: #fff; }
  .facts { display: flex; gap: 30px; flex-wrap: wrap; }
  .facts div b { display: block; font-family: var(--serif); font-size: 26px; line-height: 1.1; }
  .facts div span { font-size: 13px; color: var(--soft); }

  /* ---------- converter ---------- */
  .stack { position: relative; }
  .float { position: absolute; width: 58px; height: 58px; border-radius: 18px; display: grid; place-items: center; font-family: var(--serif); font-size: 28px; font-weight: 700; color: #fff; box-shadow: 0 18px 30px -14px rgba(20,23,46,.5); animation: bob 6s ease-in-out infinite; z-index: 2; }
  .f1 { background: linear-gradient(145deg, #ffb237, #e57d00); top: -26px; right: 22px; }
  .f2 { background: linear-gradient(145deg, #2f3670, #14172e); bottom: -22px; left: -24px; animation-delay: -2s; }
  .f3 { background: linear-gradient(145deg, #2aa57a, #17825a); top: 46%; right: -26px; width: 50px; height: 50px; font-size: 24px; animation-delay: -4s; }
  @keyframes bob { 0%,100% { transform: translateY(0) rotate(-6deg); } 50% { transform: translateY(-12px) rotate(6deg); } }

  .converter { background: var(--card); border: 1px solid var(--line); border-radius: 26px; padding: 28px; box-shadow: 0 40px 70px -40px rgba(20,23,46,.55), 0 2px 0 #fff inset; position: relative; z-index: 1; }
  .converter h3 { font-size: 20px; margin-bottom: 4px; }
  .converter .hint { font-size: 13.5px; color: var(--soft); margin-bottom: 18px; }
  label { font-size: 11.5px; text-transform: uppercase; letter-spacing: .12em; color: var(--soft); font-weight: 600; }
  .row { display: grid; grid-template-columns: 1fr 128px; gap: 10px; margin: 7px 0 14px; }
  input, select { font: inherit; font-size: 16px; padding: 14px 15px; border: 1.6px solid var(--line); border-radius: 12px; background: #fffdf8; color: var(--ink); width: 100%; transition: .15s; }
  input[readonly] { background: #f7f1e3; font-weight: 600; }
  input:focus, select:focus { outline: none; border-color: var(--saffron); box-shadow: 0 0 0 4px rgba(242,147,13,.16); }
  .swap-line { display: flex; align-items: center; gap: 12px; margin: 2px 0 10px; }
  .swap-line::before, .swap-line::after { content: ""; flex: 1; height: 1px; background: var(--line); }
  .swap { border: 1.6px solid var(--line); background: #fff; width: 42px; height: 42px; border-radius: 50%; font-size: 18px; cursor: pointer; color: var(--ink); transition: .25s; }
  .swap:hover { border-color: var(--saffron); color: var(--saffron-d); transform: rotate(180deg); }
  .pairs { display: flex; gap: 8px; flex-wrap: wrap; margin-bottom: 16px; }
  .pairs button { font: inherit; font-size: 13px; font-weight: 500; padding: 6px 12px; border-radius: 999px; border: 1px solid var(--line); background: #fff; color: var(--ink-2); cursor: pointer; transition: .15s; }
  .pairs button:hover { background: var(--ink); color: #fff; border-color: var(--ink); }
  .result { background: linear-gradient(150deg, #23284d, #14172e); color: #fff; border-radius: 18px; padding: 22px 24px; min-height: 118px; position: relative; overflow: hidden; }
  .result::after { content: "₹"; position: absolute; right: -6px; bottom: -34px; font-family: var(--serif); font-size: 140px; color: rgba(255,255,255,.05); }
  .result small { color: #b6bbdf; font-size: 13px; position: relative; z-index: 1; display: block; }
  .result .big { font-family: var(--serif); font-size: 38px; font-weight: 700; margin: 3px 0 5px; word-break: break-word; position: relative; z-index: 1; }
  .error { color: #ffb8ad; font-size: 15px; }

  /* ---------- ticker ---------- */
  .ticker { background: var(--ink); color: #fff; overflow: hidden; border-block: 1px solid #000; }
  .ticker .track { display: flex; width: max-content; animation: slide 38s linear infinite; }
  .ticker:hover .track { animation-play-state: paused; }
  .ticker span { padding: 13px 30px; font-size: 14px; white-space: nowrap; color: #d9dcf5; }
  .ticker span b { color: #fff; font-weight: 600; margin-right: 8px; }
  .ticker span em { font-style: normal; color: var(--saffron); margin-right: 5px; }
  @keyframes slide { to { transform: translateX(-50%); } }

  /* ---------- sections ---------- */
  section { padding: 84px 0; }
  .head { max-width: 580px; margin-bottom: 40px; }
  .head .chip { margin-bottom: 14px; }
  .head h2 { font-size: clamp(32px, 4vw, 44px); line-height: 1.1; margin-bottom: 12px; }
  .head p { color: var(--soft); font-size: 17px; }
  .alt { background: #fff; border-block: 1px solid var(--line); }

  .steps { display: grid; grid-template-columns: repeat(3, 1fr); gap: 22px; }
  .step { background: var(--paper); border: 1px solid var(--line); border-radius: 22px; padding: 30px 26px; position: relative; transition: .25s; }
  .step:hover { transform: translateY(-6px); box-shadow: 0 26px 40px -28px rgba(20,23,46,.5); }
  .step .ic { width: 52px; height: 52px; border-radius: 16px; background: var(--peach); display: grid; place-items: center; font-size: 25px; margin-bottom: 18px; }
  .step .n { position: absolute; top: 22px; right: 26px; font-family: var(--serif); font-size: 44px; font-weight: 700; color: rgba(20,23,46,.07); }
  .step h3 { font-size: 22px; margin-bottom: 8px; }
  .step p { color: var(--soft); font-size: 15.5px; }

  .tools { display: flex; gap: 10px; flex-wrap: wrap; margin-bottom: 24px; }
  .tools input { width: 170px; }
  .grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(210px, 1fr)); gap: 14px; }
  .scrollbox { max-height: 540px; overflow-y: auto; padding: 14px; border: 1px solid var(--line); border-radius: 22px; background: rgba(255,255,255,.55); scrollbar-width: thin; scrollbar-color: var(--saffron) transparent; }
  .scrollbox::-webkit-scrollbar { width: 10px; }
  .scrollbox::-webkit-scrollbar-thumb { background: var(--saffron); border-radius: 10px; border: 2px solid #fff9ee; }
  .tile { background: #fff; border: 1px solid var(--line); border-radius: 18px; padding: 18px 20px; display: flex; flex-direction: column; gap: 2px; transition: .2s; position: relative; overflow: hidden; }
  .tile:hover { border-color: var(--saffron); transform: translateY(-3px); }
  .tile:first-child { background: linear-gradient(150deg, #fff3da, #ffe2b8); border-color: #f5c77d; }
  .tile span { font-size: 12px; letter-spacing: .12em; color: var(--soft); font-weight: 600; }
  .tile strong { font-family: var(--serif); font-size: 26px; word-break: break-word; }
  .tile small { font-size: 12.5px; color: var(--soft); }

  /* api */
  .api { background: var(--ink); color: #e9ebff; }
  .api .head h2 { color: #fff; } .api .head p { color: #aeb3d9; } .api .chip { background: rgba(255,255,255,.08); border-color: rgba(255,255,255,.14); color: #ffc470; }
  .api .cols { display: grid; grid-template-columns: 1.15fr 1fr; gap: 26px; align-items: start; }
  .routes { display: flex; flex-direction: column; gap: 12px; }
  .route { display: grid; grid-template-columns: auto 1fr auto; gap: 14px; align-items: center; background: rgba(255,255,255,.05); border: 1px solid rgba(255,255,255,.1); border-radius: 16px; padding: 15px 18px; transition: .2s; }
  .route:hover { background: rgba(255,255,255,.09); border-color: rgba(255,196,112,.5); }
  .route .m { font-size: 12px; font-weight: 700; letter-spacing: .08em; color: #5be0a8; background: rgba(91,224,168,.12); padding: 5px 10px; border-radius: 8px; }
  .route code { font-family: Consolas, "Courier New", monospace; font-size: 13.5px; color: #fff; word-break: break-all; display: block; }
  .route small { color: #aeb3d9; font-size: 13px; }
  .route a { font-size: 13.5px; font-weight: 600; color: #ffc470; padding: 7px 14px; border: 1px solid rgba(255,196,112,.4); border-radius: 999px; }
  .route a:hover { background: #ffc470; color: var(--ink); }
  .api .cols > *, .route > div { min-width: 0; }
  pre { background: #0b0d20; border: 1px solid rgba(255,255,255,.1); padding: 22px; border-radius: 18px; font-family: Consolas, "Courier New", monospace; font-size: 13.5px; line-height: 1.75; overflow-x: auto; color: #cfd3f7; }
  pre .k { color: #ffc470; } pre .s { color: #5be0a8; } pre .c { color: #7a80ab; }
  .bar { display: flex; gap: 7px; margin-bottom: 14px; } .bar i { width: 11px; height: 11px; border-radius: 50%; background: #ff6b5e; } .bar i:nth-child(2) { background: #ffc13d; } .bar i:nth-child(3) { background: #2fcf6d; }

  footer { padding: 34px 0 44px; color: var(--soft); font-size: 14px; text-align: center; background: var(--paper); }
  footer b { font-family: var(--serif); color: var(--ink); }

  .flag { width: 26px; height: 19px; border-radius: 4px; object-fit: cover; box-shadow: 0 0 0 1px rgba(20,23,46,.18); vertical-align: middle; background: #e9e4d6; flex: none; }
  .sel { position: relative; }
  .sel .flagslot { position: absolute; left: 12px; top: 50%; margin-top: -9.5px; pointer-events: none; line-height: 0; }
  .sel select { display: none; }
  .dd { width: 100%; display: flex; align-items: center; gap: 10px; font: inherit; font-size: 16px; padding: 14px 12px; border: 1.6px solid var(--line); border-radius: 12px; background: #fffdf8; color: var(--ink); cursor: pointer; text-align: left; transition: .15s; }
  .dd:hover, .sel.open .dd { border-color: var(--saffron); }
  .dd:focus-visible { outline: none; box-shadow: 0 0 0 4px rgba(242,147,13,.16); border-color: var(--saffron); }
  .dd b { font-weight: 600; flex: 1; }
  .dd .car { color: var(--soft); font-size: 12px; }
  .ddlist { position: absolute; right: 0; top: calc(100% + 6px); width: 270px; max-width: 86vw; background: #fff; border: 1px solid var(--line); border-radius: 16px; box-shadow: 0 28px 50px -22px rgba(20,23,46,.55); z-index: 50; padding: 8px; }
  .ddlist[hidden] { display: none; }
  .tools .ddlist { left: 0; right: auto; }
  .ddsearch { width: 100%; padding: 10px 12px; font-size: 14.5px; border-radius: 10px; margin-bottom: 6px; }
  .ddopts { max-height: 270px; overflow-y: auto; }
  .ddopt { display: flex; align-items: center; gap: 10px; padding: 8px 10px; border-radius: 10px; cursor: pointer; }
  .ddopt:hover { background: var(--peach); }
  .ddopt.on { background: #fff1d6; }
  .ddopt b { font-weight: 600; font-size: 14.5px; min-width: 38px; }
  .ddopt small { color: var(--soft); font-size: 13px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
  .ddnone { padding: 12px; color: var(--soft); font-size: 14px; }
  .stack:has(.sel.open) .float { opacity: 0; }
  .pairs button { display: inline-flex; align-items: center; gap: 6px; }
  .pairs button .flag { width: 20px; height: 14px; border-radius: 3px; }
  .result .fl { display: flex; align-items: center; gap: 10px; margin-bottom: 8px; position: relative; z-index: 1; color: #b6bbdf; }
  .result .fl .flag { width: 34px; height: 24px; border-radius: 5px; box-shadow: 0 0 0 1px rgba(255,255,255,.25); }
  .tile .top { display: flex; align-items: center; gap: 9px; margin-bottom: 4px; }
  .ticker span { display: inline-flex; align-items: center; }
  .ticker span .flag { width: 22px; height: 16px; border-radius: 3px; margin-right: 9px; box-shadow: 0 0 0 1px rgba(255,255,255,.25); }
  .copy { font: inherit; font-size: 13.5px; font-weight: 600; padding: 8px 14px; border-radius: 10px; border: 1.5px solid var(--line); background: #fff; color: var(--ink-2); cursor: pointer; transition: .15s; white-space: nowrap; }
  .copy:hover { border-color: var(--saffron); color: var(--saffron-d); }
  .copy.ok { background: var(--green); border-color: var(--green); color: #fff; }
  .copy.sm { padding: 6px 13px; font-size: 13px; border-radius: 999px; }
  .apirow { display: flex; gap: 8px; flex-wrap: wrap; margin-top: 12px; }
  .acts { display: flex; gap: 8px; align-items: center; }
  .api .copy { background: transparent; color: #ffc470; border-color: rgba(255,196,112,.4); }
  .api .copy:hover { background: #ffc470; color: var(--ink); }
  .api .copy.ok { background: #2fcf6d; border-color: #2fcf6d; color: #0b0d20; }
  .codehead { display: flex; align-items: center; justify-content: space-between; gap: 10px; margin-bottom: 12px; flex-wrap: wrap; }
  .codehead .bar { margin-bottom: 0; }
  .tabs { display: flex; gap: 4px; background: rgba(255,255,255,.07); padding: 4px; border-radius: 10px; flex-wrap: wrap; }
  .tabs button { font: inherit; font-size: 12.5px; font-weight: 600; color: #aeb3d9; background: transparent; border: 0; padding: 6px 10px; border-radius: 7px; cursor: pointer; }
  .tabs button.on { background: #ffc470; color: var(--ink); }
  .reveal { opacity: 0; transform: translateY(22px); transition: opacity .7s ease, transform .7s ease; }
  .reveal.in { opacity: 1; transform: none; }

  @media (max-width: 900px) {
    .hero { grid-template-columns: 1fr; gap: 44px; padding-bottom: 60px; }
    .steps, .api .cols { grid-template-columns: 1fr; }
    nav ul { display: none; }
    .float { display: none; }
    .scrollbox { max-height: 460px; padding: 10px; }
    section { padding: 60px 0; }
    .route { grid-template-columns: auto 1fr; } .route .acts { grid-column: 1 / -1; justify-content: center; }
  }
  @media (prefers-reduced-motion: reduce) {
    *, *::before, *::after { animation: none !important; transition: none !important; }
    .reveal { opacity: 1; transform: none; }
  }
</style>
</head>
<body>

<div class="stage">
  <div class="wrap">
    <nav>
      <a class="brand" href="#top"><i>₹</i> Mudra</a>
      <ul>
        <li><a href="#how">How it works</a></li>
        <li><a href="#compare">Compare</a></li>
        <li><a href="#api">API</a></li>
      </ul>
      <div class="status"><span class="dot" id="dot"></span><span id="statusText">Connecting...</span></div>
    </nav>

    <header class="hero" id="top">
      <div>
        <div class="chip">● Live exchange rates</div>
        <h1>Know what your money is <em>really</em> worth.</h1>
        <p class="lead">Convert rupees, dollars, euros and more at today's market rates. Built on our own Java API, with no sign-up and no clutter.</p>
        <div class="btns">
          <a class="btn solid" href="#converter">Convert now →</a>
          <a class="btn ghost" href="#api">See the API</a>
        </div>
        <div class="facts">
          <div><b id="nCur">12+</b><span>Currencies</span></div>
          <div><b>4</b><span>API routes</span></div>
          <div><b>1 hr</b><span>Rate refresh</span></div>
        </div>
      </div>

      <div class="stack">
        <div class="float f1">$</div><div class="float f2">€</div><div class="float f3">£</div>
        <div class="converter" id="converter">
          <h3>Currency converter</h3>
          <p class="hint">Type an amount, the result updates instantly.</p>
          <label for="amount">Amount</label>
          <div class="row">
            <input id="amount" type="number" min="0" step="any" value="1000" inputmode="decimal">
            <div class="sel"><span class="flagslot" data-for="from"></span><select id="from" aria-label="From currency"></select></div>
          </div>
          <div class="swap-line"><button class="swap" id="swap" title="Swap currencies" aria-label="Swap currencies">⇅</button></div>
          <label for="outbox">Converted to</label>
          <div class="row">
            <input id="outbox" type="text" readonly aria-label="Converted amount" value="">
            <div class="sel"><span class="flagslot" data-for="to"></span><select id="to" aria-label="To currency"></select></div>
          </div>
          <div class="pairs" id="pairs">
            <button data-p="INR,USD">INR → USD</button>
            <button data-p="USD,INR">USD → INR</button>
            <button data-p="EUR,INR">EUR → INR</button>
            <button data-p="GBP,INR">GBP → INR</button>
            <button data-p="AED,INR">AED → INR</button>
          </div>
          <div class="result" id="result"><small>Loading rates...</small></div>
          <div class="apirow"><button type="button" class="copy" id="copyLink">🔗 Copy API link</button><button type="button" class="copy" id="copyCurl">Copy as cURL</button></div>
        </div>
      </div>
    </header>
  </div>
</div>

<div class="ticker" aria-label="Live rates in rupees"><div class="track" id="track"></div></div>

<section class="alt" id="how">
  <div class="wrap">
    <div class="head reveal"><div class="chip">How it works</div><h2>Simple on the surface, solid underneath.</h2><p>Three steps, all done by the Java server behind this page.</p></div>
    <div class="steps">
      <div class="step reveal"><span class="n">01</span><div class="ic">🌐</div><h3>Fetch live rates</h3><p>The server asks a public exchange-rate API for today's rates and keeps them in a HashMap for instant lookup.</p></div>
      <div class="step reveal"><span class="n">02</span><div class="ic">🔁</div><h3>Convert</h3><p>Your amount goes through US dollars, so any currency can be changed into any other with one formula.</p></div>
      <div class="step reveal"><span class="n">03</span><div class="ic">🛟</div><h3>Always works</h3><p>If the internet or the rate service is down, the server switches to backup rates and tells you.</p></div>
    </div>
  </div>
</section>

<section id="compare">
  <div class="wrap">
    <div class="head reveal"><div class="chip">Compare</div><h2>One amount, every currency.</h2><p>Pick an amount and see it in all currencies, sorted from largest to smallest.</p></div>
    <div class="tools reveal">
      <input id="cAmount" type="number" min="0" step="any" value="1000" aria-label="Amount">
      <div class="sel" style="width:150px"><span class="flagslot" data-for="cFrom"></span><select id="cFrom" aria-label="Currency"></select></div>
    </div>
    <div class="scrollbox" id="scrollbox"><div class="grid" id="grid"></div></div>
  </div>
</section>

<section class="api" id="api">
  <div class="wrap">
    <div class="head reveal"><div class="chip">Developers</div><h2>The API behind it all.</h2><p>Every feature on this page is a plain REST route. Press Try to open one, or Copy to use it in your own code.</p></div>
    <div class="cols">
      <div class="routes reveal">
        <div class="route"><span class="m">GET</span><div><code>/convert?amount=1000&amp;from=INR&amp;to=USD</code><small>Convert an amount</small></div><div class="acts"><a href="/convert?amount=1000&from=INR&to=USD" target="_blank">Try</a><button type="button" class="copy sm" data-path="/convert?amount=1000&amp;from=INR&amp;to=USD">Copy</button></div></div>
        <div class="route"><span class="m">GET</span><div><code>/rates?base=INR</code><small>All rates for a base currency</small></div><div class="acts"><a href="/rates?base=INR" target="_blank">Try</a><button type="button" class="copy sm" data-path="/rates?base=INR">Copy</button></div></div>
        <div class="route"><span class="m">GET</span><div><code>/compare?amount=1000&amp;from=INR</code><small>One amount in every currency, sorted</small></div><div class="acts"><a href="/compare?amount=1000&from=INR" target="_blank">Try</a><button type="button" class="copy sm" data-path="/compare?amount=1000&amp;from=INR">Copy</button></div></div>
        <div class="route"><span class="m">GET</span><div><code>/currencies</code><small>List of supported currencies</small></div><div class="acts"><a href="/currencies" target="_blank">Try</a><button type="button" class="copy sm" data-path="/currencies">Copy</button></div></div>
      </div>
      <div class="reveal">
        <div class="codehead">
          <div class="tabs" id="tabs">
            <button type="button" class="on" data-tab="resp">Response</button>
            <button type="button" data-tab="curl">cURL</button>
            <button type="button" data-tab="js">JavaScript</button>
            <button type="button" data-tab="py">Python</button>
            <button type="button" data-tab="java">Java</button>
          </div>
          <button type="button" class="copy sm" id="copyCode">Copy</button>
        </div>
<pre id="codeview"><span class="c">// GET /convert?amount=1000&amp;from=INR&amp;to=USD</span>
{
  <span class="k">"from"</span>: <span class="s">"INR"</span>,
  <span class="k">"to"</span>: <span class="s">"USD"</span>,
  <span class="k">"amount"</span>: 1000.0,
  <span class="k">"result"</span>: 11.98,
  <span class="k">"rate"</span>: 0.011976,
  <span class="k">"source"</span>: <span class="s">"live"</span>,
  <span class="k">"updated"</span>: <span class="s">"2026-12-12T10:30:00Z"</span>
}</pre>
      </div>
    </div>
  </div>
</section>

<footer>
  <div class="wrap"><b>Mudra</b> is a Java mini project. Rates come from <a href="https://www.exchangerate-api.com" target="_blank" rel="noopener" style="text-decoration:underline">Exchange Rate API</a> and are for information only.</div>
</footer>

<script>
const $ = id => document.getElementById(id);
let currencies = [];
const symbols = { INR: '₹', USD: '$', EUR: '€', GBP: '£', JPY: '¥', CNY: '¥', AED: 'AED ', SAR: 'SAR ', CHF: 'CHF ', AUD: 'A$', CAD: 'C$', SGD: 'S$' };
const fmt = (n, max = 2) => Number(n).toLocaleString('en-IN', { maximumFractionDigits: max });
const FLAG_OVERRIDE = { USD: 'us', EUR: 'eu', ANG: 'cw', XAF: 'cm', XOF: 'sn', XCD: 'ag', XPF: 'pf', XDR: 'un' };
const flagCode = c => FLAG_OVERRIDE[c] || c.slice(0, 2).toLowerCase();
const flag = c => `<img class="flag" src="https://flagcdn.com/w40/${flagCode(c)}.png" srcset="https://flagcdn.com/w80/${flagCode(c)}.png 2x" alt="${c} flag" loading="lazy" onerror="this.style.visibility='hidden'">`;
function closeAllDD() { document.querySelectorAll('.ddlist').forEach(l => { l.hidden = true; l.parentNode.classList.remove('open'); }); }
function buildDDs() {
  document.querySelectorAll('.sel').forEach(w => {
    const sel = w.querySelector('select');
    const slot = w.querySelector('.flagslot'); if (slot) slot.remove();
    const btn = document.createElement('button'); btn.type = 'button'; btn.className = 'dd'; btn.setAttribute('aria-haspopup', 'listbox');
    const list = document.createElement('div'); list.className = 'ddlist'; list.hidden = true;
    list.innerHTML = '<input class="ddsearch" type="text" placeholder="Search currency" aria-label="Search currency"><div class="ddopts" role="listbox"></div>';
    w.append(btn, list);
    const opts = list.querySelector('.ddopts'), search = list.querySelector('.ddsearch');
    const render = q => {
      const t = q.trim().toLowerCase();
      opts.innerHTML = currencies.filter(c => !t || c.code.toLowerCase().includes(t) || nameOf(c.code, c.name).toLowerCase().includes(t))
        .map(c => `<div class="ddopt${c.code === sel.value ? ' on' : ''}" role="option" data-code="${c.code}">${flag(c.code)}<b>${c.code}</b><small>${esc(nameOf(c.code, c.name))}</small></div>`).join('') || '<div class="ddnone">No match</div>';
    };
    btn.addEventListener('click', () => {
      const wasClosed = list.hidden; closeAllDD();
      if (wasClosed) { search.value = ''; render(''); list.hidden = false; w.classList.add('open'); search.focus(); }
    });
    search.addEventListener('input', () => render(search.value));
    opts.addEventListener('click', e => {
      const o = e.target.closest('.ddopt'); if (!o) return;
      sel.value = o.dataset.code; sel.dispatchEvent(new Event('input')); closeAllDD(); btn.focus();
    });
    w.addEventListener('keydown', e => { if (e.key === 'Escape') { closeAllDD(); btn.focus(); } });
  });
  document.addEventListener('click', e => { if (!e.target.closest('.sel')) closeAllDD(); });
}
function updateFlags() {
  document.querySelectorAll('.sel').forEach(w => {
    const sel = w.querySelector('select'), btn = w.querySelector('.dd');
    if (btn) btn.innerHTML = `${flag(sel.value)}<b>${sel.value}</b><span class="car">▾</span>`;
  });
}
const dn = (() => { try { return new Intl.DisplayNames(['en'], { type: 'currency' }); } catch (e) { return null; } })();
const nameOf = (code, given) => (given && given !== code) ? given : ((dn && dn.of(code)) || code);
const esc = s => String(s).replace(/[&<>"]/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]));

async function api(path) {
  const res = await fetch(path);
  const data = await res.json();
  if (!res.ok) throw new Error(data.error || 'Request failed');
  return data;
}

function setStatus(source) {
  $('dot').className = 'dot ' + source;
  $('statusText').textContent = source === 'live' ? 'Live rates' : 'Backup rates (offline)';
}

function fillSelect(sel, value) {
  sel.innerHTML = currencies.map(c => `<option value="${c.code}" title="${esc(c.name)}">${c.code}</option>`).join('');
  sel.value = value;
}

let timer, timer2;
function scheduleConvert() { clearTimeout(timer); timer = setTimeout(convert, 220); }

const BASE = location.origin;
const SNIPS = {
  curl: () => `curl "${BASE}/convert?amount=1000&from=INR&to=USD"`,
  js: () => `const res = await fetch("${BASE}/convert?amount=1000&from=INR&to=USD");
const data = await res.json();
console.log(data.result);`,
  py: () => `import requests

r = requests.get("${BASE}/convert",
                 params={"amount": 1000, "from": "INR", "to": "USD"})
print(r.json()["result"])`,
  java: () => `var client = java.net.http.HttpClient.newHttpClient();
var req = java.net.http.HttpRequest.newBuilder(
        java.net.URI.create("${BASE}/convert?amount=1000&from=INR&to=USD")).build();
System.out.println(client.send(req, java.net.http.HttpResponse.BodyHandlers.ofString()).body());`
};

async function copyText(text, btn) {
  try { await navigator.clipboard.writeText(text); }
  catch (e) {
    const ta = document.createElement('textarea');
    ta.value = text; ta.style.position = 'fixed'; ta.style.opacity = '0';
    document.body.appendChild(ta); ta.select();
    try { document.execCommand('copy'); } catch (e2) { /* ignore */ }
    ta.remove();
  }
  if (btn) {
    if (!btn.dataset.label) btn.dataset.label = btn.textContent;
    btn.textContent = 'Copied ✓'; btn.classList.add('ok');
    clearTimeout(btn._t);
    btn._t = setTimeout(() => { btn.textContent = btn.dataset.label; btn.classList.remove('ok'); }, 1600);
  }
}

function setupCopy() {
  const apiLink = () => `${BASE}/convert?amount=${encodeURIComponent($('amount').value || 0)}&from=${$('from').value}&to=${$('to').value}`;
  $('copyLink').addEventListener('click', e => copyText(apiLink(), e.currentTarget));
  $('copyCurl').addEventListener('click', e => copyText(`curl "${apiLink()}"`, e.currentTarget));
  document.querySelectorAll('.copy[data-path]').forEach(b => b.addEventListener('click', () => copyText(BASE + b.dataset.path, b)));
  const view = $('codeview'), respHtml = view.innerHTML;
  let tab = 'resp';
  $('tabs').addEventListener('click', e => {
    const t = e.target.closest('button'); if (!t) return;
    tab = t.dataset.tab;
    document.querySelectorAll('#tabs button').forEach(x => x.classList.toggle('on', x === t));
    if (tab === 'resp') view.innerHTML = respHtml; else view.textContent = SNIPS[tab]();
  });
  $('copyCode').addEventListener('click', e => copyText(view.textContent, e.currentTarget));
}

let reloaded = false;
async function reloadCurrencies() {
  // the server may have got live rates after this page loaded: fetch the full list once
  if (reloaded) return; reloaded = true;
  try {
    const keep = [$('from').value, $('to').value, $('cFrom').value];
    currencies = await api('/currencies');
    fillSelect($('from'), keep[0]); fillSelect($('to'), keep[1]); fillSelect($('cFrom'), keep[2]);
    $('nCur').textContent = currencies.length;
    updateFlags(); compare(); ticker();
  } catch (e) { reloaded = false; }
}

async function convert() {
  const amount = $('amount').value, from = $('from').value, to = $('to').value;
  const box = $('result');
  if (amount === '' || Number(amount) < 0) { box.innerHTML = '<div class="error">Enter an amount of 0 or more.</div>'; $('outbox').value = ''; return; }
  try {
    const d = await api(`/convert?amount=${encodeURIComponent(amount)}&from=${from}&to=${to}`);
    setStatus(d.source);
    if (d.source === 'live' && currencies.length < 50) reloadCurrencies();
    $('outbox').value = fmt(d.result);
    const name = c => nameOf(c, (currencies.find(x => x.code === c) || {}).name);
    box.innerHTML = `<div class="fl">${flag(d.from)} <span>→</span> ${flag(d.to)}</div><small>${fmt(d.amount, 6)} ${esc(name(d.from))} =</small>
      <div class="big">${(symbols[d.to] || '').trim().length <= 2 ? (symbols[d.to] || '') : ''}${fmt(d.result)} ${d.to}</div>
      <small>1 ${d.from} = ${fmt(d.rate, 6)} ${d.to} &middot; updated ${new Date(d.updated).toLocaleString()}</small>`;
  } catch (e) {
    box.innerHTML = `<div class="error">${esc(e.message)}</div>`;
    $('outbox').value = '';
  }
}

async function compare() {
  const amount = $('cAmount').value, from = $('cFrom').value;
  if (amount === '' || Number(amount) < 0) { $('grid').innerHTML = ''; return; }
  try {
    const d = await api(`/compare?amount=${encodeURIComponent(amount)}&from=${from}`);
    $('grid').innerHTML = d.results.map((r, i) => {
      const nm = nameOf(r.code, (currencies.find(x => x.code === r.code) || {}).name);
      return `<div class="tile"><div class="top">${flag(r.code)}<span>${r.code}</span></div><strong>${symbols[r.code] || ''}${fmt(r.value)}</strong><small>${esc(nm)}${i === 0 ? ' · highest' : ''}</small></div>`;
    }).join('');
  } catch (e) { $('grid').innerHTML = `<div class="tile">${esc(e.message)}</div>`; }
}

async function ticker() {
  try {
    const d = await api('/rates?base=INR');
    const want = ['USD', 'EUR', 'GBP', 'AED', 'JPY', 'AUD', 'CAD', 'SGD', 'CHF', 'SAR', 'CNY'];
    const items = want.filter(c => d.rates[c]).map(c => `<span>${flag(c)}<b>${c}</b><em>₹</em>${fmt(1 / d.rates[c], c === 'JPY' || c === 'CNY' ? 3 : 2)}</span>`).join('');
    $('track').innerHTML = items + items; // twice, so the slide loops without a gap
  } catch (e) { $('track').innerHTML = '<span>Rates unavailable</span>'; }
}

function reveal() {
  const els = document.querySelectorAll('.reveal');
  if (!('IntersectionObserver' in window)) { els.forEach(e => e.classList.add('in')); return; }
  const io = new IntersectionObserver(es => es.forEach(e => { if (e.isIntersecting) { e.target.classList.add('in'); io.unobserve(e.target); } }), { threshold: .12 });
  els.forEach((e, i) => { e.style.transitionDelay = (i % 3) * 90 + 'ms'; io.observe(e); });
}

async function init() {
  reveal();
  try {
    currencies = await api('/currencies');
    $('nCur').textContent = currencies.length;
    fillSelect($('from'), 'INR'); fillSelect($('to'), 'USD'); fillSelect($('cFrom'), 'INR');
    ['amount', 'from', 'to'].forEach(id => $(id).addEventListener('input', scheduleConvert));
    ['from', 'to', 'cFrom'].forEach(id => $(id).addEventListener('input', updateFlags));
    document.querySelectorAll('#pairs button').forEach(b => { const [f, t] = b.dataset.p.split(','); b.innerHTML = `${flag(f)}${f} → ${flag(t)}${t}`; });
    ['cAmount', 'cFrom'].forEach(id => $(id).addEventListener('input', () => { clearTimeout(timer2); timer2 = setTimeout(compare, 220); }));
    $('swap').addEventListener('click', () => { const f = $('from').value; $('from').value = $('to').value; $('to').value = f; updateFlags(); convert(); });
    $('pairs').addEventListener('click', e => {
      const b = e.target.closest('button'); if (!b) return;
      const [f, t] = b.dataset.p.split(',');
      $('from').value = f; $('to').value = t; updateFlags(); convert();
    });
    setupCopy(); buildDDs(); updateFlags(); convert(); compare(); ticker();
  } catch (e) {
    $('statusText').textContent = 'Server not reachable';
    $('result').innerHTML = '<div class="error">Start the Java server and refresh this page.</div>';
  }
}
init();
</script>
</body>
</html>
""";
}
