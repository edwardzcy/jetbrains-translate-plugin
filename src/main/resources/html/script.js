(function () {
    var data = window.TRANSLATION_DATA;
    var app = document.getElementById('app');

    if (!data) {
        app.innerHTML = '<div class="card error-card"><div class="error-text">No data available.</div></div>';
        return;
    }

    var html = '';

    // Source text card
    html += '<div class="card">';
    html += '  <div class="label">Source</div>';
    html += '  <div class="source-text">' + escapeHtml(data.query) + '</div>';
    html += '</div>';

    // Translation result card
    if (data.isSuccess && data.translation && data.translation.length > 0) {
        html += '<div class="card">';
        html += '  <div class="label">Translation</div>';
        html += '  <div class="translation-text">' + escapeHtml(data.translation.join('\n')) + '</div>';
        if (data.langPair) {
            var parts = data.langPair.split('2');
            if (parts.length === 2) {
                html += '  <div class="lang-pair">' + parts[0].toUpperCase() + ' &rarr; ' + parts[1].toUpperCase() + '</div>';
            }
        }
        html += '</div>';
    } else {
        var errMsg = data.errorMessage || ('API Error (code: ' + data.errorCode + ')');
        html += '<div class="card error-card">';
        html += '  <div class="label">Error</div>';
        html += '  <div class="error-text">' + escapeHtml(errMsg) + '</div>';
        html += '</div>';
    }

    // Footer buttons
    html += '<div class="footer">';
    if (data.isSuccess) {
        html += '  <button class="btn btn-copy" id="copyBtn">Copy</button>';
    }
    html += '  <button class="btn btn-close" id="closeBtn">Close</button>';
    html += '</div>';

    app.innerHTML = html;

    // Copy button - use Kotlin bridge to access system clipboard
    var copyBtn = document.getElementById('copyBtn');
    if (copyBtn) {
        copyBtn.addEventListener('click', function () {
            var text = data.translation.join('\n');
            if (typeof COPY_TEXT === 'function') {
                COPY_TEXT(text);
                copyBtn.textContent = 'Copied!';
                setTimeout(function () { copyBtn.textContent = 'Copy'; }, 1500);
            }
        });
    }

    // Close button
    var closeBtn = document.getElementById('closeBtn');
    if (closeBtn) {
        closeBtn.addEventListener('click', function () {
            if (typeof CLOSE_POPUP === 'function') {
                CLOSE_POPUP();
            }
        });
    }

    function escapeHtml(text) {
        var div = document.createElement('div');
        div.appendChild(document.createTextNode(text));
        return div.innerHTML;
    }
})();
