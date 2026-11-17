/* 心飞到家 · C 端列表页筛选脚本（chips 切换 + 条目过滤 + 空态显隐）
 * 2026-11-17 第 181 批：商户动态 / 商户项目 / 商户评价 三页共用同一份，
 * 避免三页各写一段同构脚本（样式同源之外，行为也同源）。
 *
 * 页面约定：
 *   筛选条  <div class="chips chips--scroll" data-list=".xxx" data-empty="#listEmpty">
 *   筛选钮  <button class="chip" data-filter="分类键" aria-pressed="false">
 *   列表项  条目元素带 data-cat="分类键 [空格分隔多个]"
 *   空态    <div class="empty-state empty-state--compact" id="listEmpty" hidden>
 */
(function () {
  function boot() {
    document.querySelectorAll('.chips--scroll[data-list]').forEach(function (bar) {
      var items = document.querySelectorAll(bar.dataset.list);
      var empty = bar.dataset.empty ? document.querySelector(bar.dataset.empty) : null;
      var more = bar.dataset.more ? document.querySelector(bar.dataset.more) : null;

      bar.querySelectorAll('.chip[data-filter]').forEach(function (chip) {
        chip.addEventListener('click', function () {
          bar.querySelectorAll('.chip[data-filter]').forEach(function (c) {
            var on = c === chip;
            c.classList.toggle('is-on', on);
            c.setAttribute('aria-pressed', on ? 'true' : 'false');
          });

          var key = chip.dataset.filter;
          var shown = 0;
          items.forEach(function (item) {
            var cats = (item.dataset.cat || '').split(/\s+/);
            var hit = key === 'all' || cats.indexOf(key) !== -1;
            item.hidden = !hit;
            if (hit) { shown += 1; }
          });
          if (empty) { empty.hidden = shown > 0; }
          if (more) { more.hidden = shown === 0; }
        });
      });
    });
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', boot);
  } else {
    boot();
  }
})();
