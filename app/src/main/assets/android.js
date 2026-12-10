(() => {
  if (window.top !== window || !window.GoldAndroid) return;
  const encode = blob => new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(reader.result.split(',')[1]);
    reader.onerror = reject;
    reader.readAsDataURL(blob);
  });
  const canShare = ({files} = {}) =>
    files?.length === 1 && files[0].type === 'image/png' && files[0].size <= 5 * 1024 * 1024;
  const share = async data => {
    if (!canShare(data)) throw new TypeError('Expected one gold estimate PNG');
    window.GoldAndroid.postMessage(JSON.stringify({
      action: 'share', data: await encode(data.files[0]), text: data.text || ''
    }));
  };
  Object.defineProperties(navigator, {
    canShare: {configurable: true, value: canShare},
    share: {configurable: true, value: share}
  });
  window.print = () => window.GoldAndroid.postMessage('{"action":"print"}');
  document.addEventListener('click', async event => {
    const anchor = event.target instanceof Element ? event.target.closest('a') : null;
    if (!anchor) return;
    if (anchor.target === '_blank') anchor.target = '_self';
    if (!anchor.hasAttribute('download') || !anchor.href.startsWith('blob:')) return;
    event.preventDefault();
    try {
      const blob = await (await fetch(anchor.href)).blob();
      window.GoldAndroid.postMessage(JSON.stringify({
        action: 'download', name: anchor.download, data: await encode(blob)
      }));
    } catch {
      alert('Could not save this download. Please try again.');
    }
  }, true);
})();
