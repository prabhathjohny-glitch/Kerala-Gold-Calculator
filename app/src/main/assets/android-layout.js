(() => {
  if (window.top !== window) return;
  const installStyle = () => {
    if (!document.head) return false;
    if (!document.getElementById('android-calculator-layout')) {
      const style = document.createElement('style');
      style.id = 'android-calculator-layout';
      style.textContent = __ANDROID_CSS__;
      document.head.appendChild(style);
    }
    return true;
  };
  if (!installStyle()) {
    const observer = new MutationObserver(() => {
      if (installStyle()) observer.disconnect();
    });
    observer.observe(document, {childList:true, subtree:true});
  }
  const applyMobileLayout = () => {
    const app = document.querySelector('.app');
    if (!app) return;
    if (app.dataset.view !== 'mobile') document.getElementById('mobileView')?.click();
    const credit = app.querySelector('.brand-tag');
    if (credit) credit.textContent = 'Powered by Prabhath Johny';
  };
  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', applyMobileLayout, {once:true});
  } else {
    applyMobileLayout();
  }
})();
