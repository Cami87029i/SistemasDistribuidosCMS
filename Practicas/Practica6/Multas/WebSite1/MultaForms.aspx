<%@ Page Language="C#" AutoEventWireup="true" CodeFile="MultaForms.aspx.cs" Inherits="MultaForms" %>

<!DOCTYPE html>

<html xmlns="http://www.w3.org/1999/xhtml">
<head runat="server">
<meta http-equiv="Content-Type" content="text/html; charset=utf-8"/>
    <title></title>
</head>
<body>
    <div>
        <asp:Label ID="Label1" runat="server" Text="CI del conductor:"></asp:Label><br />
        <asp:TextBox ID="TextBox1" runat="server"></asp:TextBox>
        <asp:Button ID="Button1" runat="server" Text="Verificar CI" OnClick="Button1_Click" />
    </div>
</body>
</html>
