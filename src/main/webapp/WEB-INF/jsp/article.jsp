<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp"/>

<article class="article-page cat-${fn:toLowerCase(fn:replace(article.category, ' ', '-'))}">
    <div class="article-head">
        <span class="tag"><c:out value="${article.category}"/></span>
        <h1><c:out value="${article.title}"/></h1>
        <div class="article-meta">
            <c:out value="${article.source}" default="Way2News"/> &middot;
            <time id="articleTime" data-iso="<c:out value='${article.publishedAt}'/>"></time>
        </div>
        <c:if test="${not empty article.imageUrl}">
            <img class="article-img" src="<c:out value='${article.imageUrl}'/>" alt="">
        </c:if>
    </div>
    <div class="article-body">
        <p class="lead"><c:out value="${article.summary}"/></p>
        <c:if test="${not empty article.content}">
            <div class="rich-text"><c:out value="${article.content}"/></div>
        </c:if>
        <c:if test="${not empty article.sourceUrl}">
            <p><a class="btn btn-primary" href="<c:out value='${article.sourceUrl}'/>" target="_blank" rel="noopener noreferrer">Read the full story at <c:out value="${article.source}"/> &rarr;</a></p>
        </c:if>
        <p><a class="btn btn-outline" href="${pageContext.request.contextPath}/">&larr; Back to news</a></p>
    </div>
    <input type="hidden" id="articleId" value="<c:out value='${article.id}'/>">
</article>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<script src="${pageContext.request.contextPath}/js/article.js"></script>
</body>
</html>
