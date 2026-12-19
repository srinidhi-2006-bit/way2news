<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp"/>

<div class="page-head">
    <div>
        <h1>Reading history</h1>
        <p>Stories you opened. This is what makes your feed smarter.</p>
    </div>
</div>

<div id="historyWrap" class="table-wrap hidden">
    <table>
        <thead><tr><th>Story</th><th>Category</th><th>Read at</th></tr></thead>
        <tbody id="historyBody"></tbody>
    </table>
</div>
<p id="emptyState" class="empty hidden">You have not read anything yet. <a href="${pageContext.request.contextPath}/feed">Open your feed</a>.</p>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<script src="${pageContext.request.contextPath}/js/history.js"></script>
</body>
</html>
