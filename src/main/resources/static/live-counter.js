// Live viewer count. Binds to [data-live-counter] wherever it appears, so the badge can be
// moved by moving that one element. Any failure hides the badge and leaves the page untouched.
(function liveCounter() {
  const el = document.querySelector("[data-live-counter]");
  if (!el) return;

  const REFRESH_MS = 30000;

  function render(count) {
    if (count === null) {
      el.hidden = true;
      el.textContent = "";
      return;
    }
    el.hidden = false;
    el.textContent = count === 1 ? "1 reading now" : `${count} reading now`;
  }

  async function update() {
    try {
      const res = await fetch("/api/v1/stats/live", { cache: "no-store" });
      if (!res.ok) throw new Error(`stats returned ${res.status}`);
      const { visitors, available } = await res.json();
      render(available && visitors > 0 ? visitors : null);
    } catch {
      render(null);
    }
  }

  update();
  setInterval(update, REFRESH_MS);
})();
