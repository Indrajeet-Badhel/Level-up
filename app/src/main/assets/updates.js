const renderBeforeUpdates = render;
render = function() {
  renderBeforeUpdates();
  if (page === 'settings') {
    const card = document.createElement('div');
    card.className = 'card';
    card.innerHTML = '<span class="pill">APP UPDATES</span><h3 style="margin-top:12px">Keep Level Up current</h3><p>Version 3.0 · Check GitHub for the latest signed update. Android will ask you to approve installation.</p><button class="primary" id="update-button">Check for updates</button><p class="small">Your study progress stays on your device. Back it up before updating.</p>';
    document.getElementById('app').prepend(card);
    document.getElementById('update-button').onclick = function(){ if(window.LevelUpUpdates) window.LevelUpUpdates.check(); else alert('Open this app on Android to check for updates.'); };
  }
};
