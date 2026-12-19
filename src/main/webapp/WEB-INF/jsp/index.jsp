<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp"/>

<section class="hero">
    <h1>Short news. Your interests.</h1>
    <p>Politics, sports, technology, finance, business, education, health and local updates in a few lines.</p>
    <form id="searchForm" class="search">
        <input id="searchInput" type="search" placeholder="Search news..." aria-label="Search news">
        <button class="btn btn-primary" type="submit">Search</button>
    </form>
</section>

<div class="chips" id="categoryChips">
    <button type="button" class="chip active" data-category="">All</button>
    <c:forEach var="cat" items="${categories}">
        <button type="button" class="chip" data-category="<c:out value='${cat.name}'/>"><c:out value="${cat.name}"/></button>
    </c:forEach>
</div>

<div id="localAreaBar" class="panel hidden" style="margin-bottom:16px;padding:12px 16px;display:flex;gap:10px;align-items:center;flex-wrap:wrap">
    <strong style="font-size:14px">Local News Location:</strong>
    <input id="homeLocalAreaInput" type="text" maxlength="80" placeholder="Enter city, town, or area (e.g., Ibrahimpatnam, Nalgonda, Pune...)" style="flex:1;min-width:220px">
    <button id="homeApplyAreaBtn" type="button" class="btn btn-primary btn-sm">Show Local News</button>
    <button id="homeCurrentLocBtn" type="button" class="btn btn-outline btn-sm">Use current location</button>
</div>

<div id="newsGrid" class="grid"></div>
<p id="emptyState" class="empty hidden">No news found. Try another category or search word.</p>
<div class="center"><button id="loadMore" type="button" class="btn btn-outline hidden">Load more</button></div>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<script src="${pageContext.request.contextPath}/js/index.js"></script>
</body>
</html>
