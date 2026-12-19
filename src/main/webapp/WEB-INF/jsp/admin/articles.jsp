<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp"/>

<div class="page-head">
    <div>
        <h1>Manage news</h1>
        <p>Add, edit, categorize and moderate short-form news.</p>
    </div>
    <button id="newArticle" type="button" class="btn btn-primary">+ New article</button>
</div>

<form id="adminSearchForm" class="toolbar">
    <input id="adminSearch" type="search" placeholder="Search title or summary..." aria-label="Search">
    <select id="adminCategory" aria-label="Filter by category">
        <option value="">All categories</option>
        <c:forEach var="cat" items="${categories}">
            <option value="<c:out value='${cat.name}'/>"><c:out value="${cat.name}"/></option>
        </c:forEach>
    </select>
    <button class="btn btn-outline" type="submit">Search</button>
</form>

<div class="table-wrap">
    <table>
        <thead><tr><th>Title</th><th>Category</th><th>Summary</th><th style="width:150px">Actions</th></tr></thead>
        <tbody id="articlesBody"></tbody>
    </table>
</div>
<div class="pager">
    <button id="prevPage" type="button" class="btn btn-outline btn-sm">&larr; Prev</button>
    <span id="pageInfo"></span>
    <button id="nextPage" type="button" class="btn btn-outline btn-sm">Next &rarr;</button>
</div>

<!-- add / edit form -->
<div id="formModal" class="modal hidden" role="dialog" aria-modal="true">
    <div class="modal-box">
        <button id="formClose" class="modal-close" type="button" aria-label="Close">&times;</button>
        <h2 id="formHeading">New article</h2>
        <form id="articleForm" novalidate>
            <label for="fTitle">Title</label>
            <input id="fTitle" type="text" maxlength="200" required>
            <label for="fSummary">Short summary (max 400 characters)</label>
            <textarea id="fSummary" maxlength="400" required></textarea>
            <div class="field-hint"><span>Keep it to about 60 words.</span><span id="summaryCount">0 / 400</span></div>
            <label for="fContent">Full story (shown when readers click "Read more", optional)</label>
            <textarea id="fContent" maxlength="6000" style="min-height:180px" placeholder="Write the complete story here. Leave a blank line between paragraphs."></textarea>
            <div class="field-hint"><span>Up to 6000 characters.</span><span id="contentCount">0 / 6000</span></div>
            <label for="fCategory">Category</label>
            <select id="fCategory">
                <c:forEach var="cat" items="${categories}">
                    <option value="<c:out value='${cat.name}'/>"><c:out value="${cat.name}"/></option>
                </c:forEach>
            </select>
            <label for="fSource">Source (optional)</label>
            <input id="fSource" type="text" maxlength="100" placeholder="Way2News Desk">
            <label for="fImage">Image URL (optional, https://...)</label>
            <input id="fImage" type="url" maxlength="500" placeholder="https://example.com/photo.jpg">
            <div id="formError" class="alert alert-error hidden"></div>
            <div class="modal-actions">
                <button class="btn btn-primary" type="submit">Save</button>
                <button id="formCancel" class="btn btn-outline" type="button">Cancel</button>
            </div>
        </form>
    </div>
</div>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<script src="${pageContext.request.contextPath}/js/admin-articles.js"></script>
</body>
</html>
