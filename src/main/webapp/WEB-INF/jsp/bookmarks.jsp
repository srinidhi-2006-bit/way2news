<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp"/>

<div class="page-head">
    <div>
        <h1>Saved articles</h1>
        <p id="savedInfo">Your bookmarked stories for later reading.</p>
    </div>
    <a class="btn btn-outline" href="${pageContext.request.contextPath}/feed">Back to feed</a>
</div>

<div id="savedGrid" class="grid"></div>
<p id="emptyState" class="empty hidden">
    No saved articles yet. Tap <strong>Save</strong> on any story card to bookmark it for later.
</p>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<script src="${pageContext.request.contextPath}/js/bookmarks.js"></script>
</body>
</html>
