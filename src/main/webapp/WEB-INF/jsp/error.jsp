<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp"/>

<div class="panel narrow" style="text-align:center">
    <h1>
        <c:choose>
            <c:when test="${status == 404}">Page not found</c:when>
            <c:when test="${status == 403}">Not allowed</c:when>
            <c:otherwise>Something went wrong</c:otherwise>
        </c:choose>
    </h1>
    <c:if test="${not empty status}"><p class="article-meta">Error <c:out value="${status}"/></p></c:if>
    <c:if test="${not empty message}"><p><c:out value="${message}"/></p></c:if>
    <p><a class="btn btn-primary" href="${pageContext.request.contextPath}/">Go to home</a></p>
</div>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
</body>
</html>
