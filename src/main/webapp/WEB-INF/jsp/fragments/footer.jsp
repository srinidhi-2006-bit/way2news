<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
</main>

<!-- article popup used by the news cards -->
<div id="modal" class="modal hidden" role="dialog" aria-modal="true">
    <div id="modalBox" class="modal-box">
        <button id="modalClose" class="modal-close" type="button" aria-label="Close">&times;</button>
        <span id="modalCategory" class="tag"></span>
        <h2 id="modalTitle"></h2>
        <p id="modalSummary" class="lead"></p>
        <div id="modalContent" class="rich-text hidden"></div>
        <p id="modalMeta" class="article-meta"></p>
        <div class="modal-actions">
            <a id="modalLink" class="btn btn-primary" href="#">Open full page</a>
            <button id="modalBookmark" class="btn btn-outline hidden" type="button">Save for later</button>
            <a id="modalSource" class="btn btn-outline hidden" href="#" target="_blank" rel="noopener noreferrer">Read at source &rarr;</a>
        </div>
    </div>
</div>
<div id="toast" class="toast"></div>

<script>
    window.W2N = {
        ctx: '<c:out value="${pageContext.request.contextPath}"/>',
        userId: '<c:out value="${currentUser.id}"/>',
        role: '<c:out value="${currentUser.role}"/>',
        localArea: '<c:out value="${currentUser.localArea}"/>',
        preferredLanguage: '<c:out value="${currentUser.preferredLanguage}"/>'
    };
</script>
<script src="${pageContext.request.contextPath}/js/app.js"></script>
