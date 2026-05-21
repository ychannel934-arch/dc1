<%@ page import="java.util.*, com.dcdoctor.model.Patient" %>

<h2>Admin</h2>

<%
for (Patient p : (List<Patient>)request.getAttribute("patients")) {
%>
    <p><%= p.getId() %> - <%= p.getName() %></p>
<%
}
%>