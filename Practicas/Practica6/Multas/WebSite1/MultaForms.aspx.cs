using System;
using System.Collections.Generic;
using System.Linq;
using System.Web;
using System.Web.UI;
using System.Web.UI.WebControls;

public partial class MultaForms : System.Web.UI.Page
{
    protected void Page_Load(object sender, EventArgs e)
    {

    }

    protected void TextBox1_TextChanged(object sender, EventArgs e)
    {

    }

    protected void Button1_Click(object sender, EventArgs e)
    {
        var clienteSegip= new SegipRef.SegipServiceSoapClient();
        bool valido= clienteSegip.verificarCI(TextBox1.Text);
        if (valido)
        {
            MessageBox.Show("Conductor validado por Segip");
            
        }
    }
}