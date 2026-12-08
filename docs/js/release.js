// Shows the latest release's version, date and size, and links the button to its APK.
// If GitHub can't be reached or the release has no APK, the page keeps its link to the releases page.
(function () {
  var info = document.getElementById('release-info');
  var link = document.getElementById('download-link');
  if (!info || !link || !window.fetch) return;

  var lang = document.documentElement.lang || 'en';

  fetch('https://api.github.com/repos/midhunhk/message-counter/releases/latest', {
    headers: { Accept: 'application/vnd.github+json' }
  })
    .then(function (response) { return response.ok ? response.json() : null; })
    .then(function (release) {
      if (!release) return;
      var apk = (release.assets || []).filter(function (asset) {
        return /\.apk$/i.test(asset.name);
      })[0];
      if (!apk) {
        info.textContent = info.dataset.none;
        return;
      }
      var date = new Date(release.published_at).toLocaleDateString(lang, {
        year: 'numeric', month: 'long', day: 'numeric'
      });
      var size = (apk.size / 1048576).toLocaleString(lang, { maximumFractionDigits: 1 }) + ' MB';
      info.textContent = info.dataset.version
        .replace('{version}', release.tag_name.replace(/^v/, ''))
        .replace('{date}', date)
        .replace('{size}', size);
      link.href = apk.browser_download_url;
    })
    .catch(function () { /* keep the link to the releases page */ });
})();
