<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp"/>

<div class="page-head">
    <div>
        <h1>Your feed</h1>
        <p id="feedInfo">Loading your stories...</p>
    </div>
    <div style="display:flex;gap:10px;flex-wrap:wrap"><button id="refreshFeedBtn" type="button" class="btn btn-primary">Refresh news</button><a class="btn btn-outline" href="${pageContext.request.contextPath}/preferences">Change categories</a></div>
</div>

<div id="feedGrid" class="grid"></div>
<p id="emptyState" class="empty hidden">
    No stories yet. <a href="${pageContext.request.contextPath}/preferences">Pick some categories</a> or ask the admin to publish news.
</p>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<script src="${pageContext.request.contextPath}/js/feed.js"></script>
</body>
</html>
