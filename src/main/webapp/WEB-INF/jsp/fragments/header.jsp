<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0, viewport-fit=cover">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <title><c:out value="${pageTitle}" default="Way2News"/> &middot; Way2News</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header class="topbar">
    <div class="topbar-inner">
        <a class="brand" href="${pageContext.request.contextPath}/">
            <span class="brand-mark">W2N</span> Way2News
        </a>
        <button class="nav-toggle" id="navToggle" type="button" aria-label="Menu">&#9776;</button>
        <nav class="nav" id="mainNav">
            <a href="${pageContext.request.contextPath}/" class="${pageId == 'home' ? 'active' : ''}">Home</a>
            <c:if test="${currentUser != null && currentUser.role != 'ADMIN'}">
                <a href="${pageContext.request.contextPath}/feed" class="${pageId == 'feed' ? 'active' : ''}">My Feed</a>
                <a href="${pageContext.request.contextPath}/preferences" class="${pageId == 'preferences' ? 'active' : ''}">My Categories</a>
                <a href="${pageContext.request.contextPath}/bookmarks" class="${pageId == 'bookmarks' ? 'active' : ''}">Saved</a>
                <a href="${pageContext.request.contextPath}/history" class="${pageId == 'history' ? 'active' : ''}">History</a>
            </c:if>
            <c:if test="${currentUser != null && currentUser.role == 'ADMIN'}">
                <a href="${pageContext.request.contextPath}/admin/dashboard" class="${pageId == 'admin-dashboard' ? 'active' : ''}">Dashboard</a>
                <a href="${pageContext.request.contextPath}/admin/articles" class="${pageId == 'admin-articles' ? 'active' : ''}">Manage News</a>
            </c:if>
        </nav>
        <div class="nav-right">
            <select id="langSelect" class="lang-select" aria-label="Select language" title="Select Language">
                <option value="English">English</option>
                <option value="Telugu">తెలుగు (Telugu)</option>
                <option value="Hindi">हिन्दी (Hindi)</option>
                <option value="Tamil">தமிழ் (Tamil)</option>
                <option value="Malayalam">മലയാളം (Malayalam)</option>
                <option value="Marathi">मराठी (Marathi)</option>
            </select>
            <c:choose>
                <c:when test="${currentUser != null}">
                    <span class="hello">Hi, <c:out value="${currentUser.name}"/></span>
                    <button id="logoutBtn" class="btn btn-ghost" type="button">Logout</button>
                </c:when>
                <c:otherwise>
                    <a class="btn btn-ghost" href="${pageContext.request.contextPath}/login">Login</a>
                    <a class="btn btn-primary" href="${pageContext.request.contextPath}/register">Sign up</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</header>
<main class="container">
