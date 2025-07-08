<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page errorPage="error.jsp" %>
<%@ page import="org.jivesoftware.openfire.*,org.jivesoftware.util.*" %>
<%@ page import="com.example.chatbot.ChatBot" %>
<%@ page import="com.example.chatbot.Constants" %>
<%@ page import="org.slf4j.Logger, org.slf4j.LoggerFactory" %>
<%@ taglib uri="admin" prefix="admin" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>

<%
    Logger log = LoggerFactory.getLogger("chatbot-settings-jsp");

    boolean update = request.getParameter("update") != null;

    if (update)
    {
        String alias = ParamUtils.getStringParameter(request, "alias",Constants.CHATBOT_ALIAS_DEFAULT);
        JiveGlobals.setProperty("chatbot.alias", alias);

        boolean enabled = request.getParameter("enabled") != null;
        JiveGlobals.setProperty("chatbot.enabled", String.valueOf(enabled));

        boolean groupchatenabled = request.getParameter("groupchat.enabled") != null;
        JiveGlobals.setProperty("chatbot.groupchat.enabled", String.valueOf(groupchatenabled));

        String componentjid = ParamUtils.getStringParameter(request, "componentjid",Constants.COMPONENT_JID_DEFAULT);
        JiveGlobals.setProperty("chatbot.componentjid", componentjid);

    }


%>
<html>
<head>
   <title><fmt:message key="config.page.settings" /></title>
   <meta name="pageID" content="chatbot-settings"/>
</head>
<body>
<admin:FlashMessage/>
<div class="jive-table">
<form action="chatbot-settings.jsp" method="post">
    <input name="csrf" value="<c:out value="${csrf}"/>" type="hidden" />
    <p>
        <table class="jive-table" cellpadding="0" cellspacing="0" border="0" width="100%">
            <thead> 
                <tr>
                    <th colspan="2"><fmt:message key="config.page.settings.description"/></th>
                </tr>
            </thead>
            <tbody> 
                <tr>
                    <td nowrap  colspan="2">
                        <input type="checkbox" name="enabled" <%= JiveGlobals.getProperty("chatbot.enabled", "true").equals("true") ? "checked" : "" %> >
                        <fmt:message key="config.page.configuration.enabled" />
                    </td>
                </tr>
                <tr>
                    <td nowrap  colspan="2">
                        <input type="checkbox" name="groupchat.enabled" <%= JiveGlobals.getProperty("chatbot.groupchat.enabled", "true").equals("true") ? "checked" : "" %> >
                        <fmt:message key="config.page.configuration.groupchat.enabled" />
                    </td>
                </tr>
                <tr>
                    <td align="left" width="150">
                        <fmt:message key="config.page.configuration.alias"/>
                    </td>
                    <td><input type="text" size="50" maxlength="100" name="alias" required
                           value="<%= JiveGlobals.getProperty("chatbot.alias", Constants.CHATBOT_ALIAS_DEFAULT) %>" />
                    </td>
                </tr>
                <tr>
                    <td align="left" width="150">
                        <fmt:message key="config.page.configuration.componentjid"/>
                    </td>
                    <td><input type="text" size="50" maxlength="100" name="componentjid" required
                               value="<%= JiveGlobals.getProperty("chatbot.componentjid", Constants.COMPONENT_JID_DEFAULT) %>" />
                    </td>
                </tr>

            </tbody>
        </table>
    </p>
    <p>
        <table class="jive-table" cellpadding="0" cellspacing="0" border="0" width="100%">
            <thead>
                <tr>
                    <th colspan="2"><fmt:message key="config.page.configuration.save.title"/></th>
                </tr>
            </thead>
            <tbody>
                <tr>
                    <th colspan="2"><input type="submit" name="update" value="<fmt:message key="config.page.configuration.submit" />">&nbsp;&nbsp;<fmt:message key="config.page.configuration.restart.warning"/></th>
                </tr>
            </tbody>
        </table>
    </p>
</form>
</div>
</body>
</html>
