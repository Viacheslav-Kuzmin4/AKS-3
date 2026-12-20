<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="html" encoding="UTF-8" indent="yes"/>

    <xsl:template name="head">
        <head>
            <meta charset="UTF-8"/>
            <title>My Store — Orders</title>
            <style>
                body { font-family: Arial, sans-serif; margin: 20px; color: #222; }
                h1 { margin-bottom: 10px; }
                table { border-collapse: collapse; width: 100%; margin-top: 10px; }
                th, td { border: 1px solid #ccc; padding: 6px 10px; text-align: left; }
                th { background: #f0f0f0; }
                a { color: #0066cc; text-decoration: none; }
                a:hover { text-decoration: underline; }
                .nav { margin-bottom: 15px; padding: 8px; background: #eef; border-radius: 4px; }
                .nav a { margin-right: 15px; font-weight: bold; }
                .back { margin-top: 15px; }
            </style>
        </head>
    </xsl:template>

    <xsl:template match="/">
        <html>
            <xsl:call-template name="head"/>
            <body>
                <div class="nav">
                    <a href="/view/products">Products</a>
                    <a href="/view/categories">Categories</a>
                    <a href="/view/orders">Orders</a>
                </div>
                <xsl:apply-templates/>
            </body>
        </html>
    </xsl:template>

    <!-- Список заказов -->
    <xsl:template match="orders">
        <h1>Orders</h1>
        <table>
            <tr>
                <th>ID</th>
                <th>Customer</th>
                <th>Status</th>
                <th>Total</th>
            </tr>
            <xsl:for-each select="order">
                <tr>
                    <td>
                        <a href="/view/orders/{id}">
                            <xsl:value-of select="id"/>
                        </a>
                    </td>
                    <td><xsl:value-of select="customerName"/></td>
                    <td><xsl:value-of select="status"/></td>
                    <td><xsl:value-of select="totalPrice"/></td>
                </tr>
            </xsl:for-each>
        </table>
    </xsl:template>

    <!-- Один заказ -->
    <xsl:template match="order">
        <h1>Order #<xsl:value-of select="id"/></h1>
        <table>
            <tr><th>Field</th><th>Value</th></tr>
            <tr><td>ID</td><td><xsl:value-of select="id"/></td></tr>
            <tr><td>Customer</td><td><xsl:value-of select="customerName"/></td></tr>
            <tr><td>Status</td><td><xsl:value-of select="status"/></td></tr>
            <tr><td>Total</td><td><xsl:value-of select="totalPrice"/></td></tr>
            <tr><td>Order date</td><td><xsl:value-of select="orderDate"/></td></tr>
        </table>

        <xsl:if test="products/product">
            <h2>Items</h2>
            <table>
                <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Price</th>
                </tr>
                <xsl:for-each select="products/product">
                    <tr>
                        <td><xsl:value-of select="id"/></td>
                        <td>
                            <a href="/view/products/{id}">
                                <xsl:value-of select="name"/>
                            </a>
                        </td>
                        <td><xsl:value-of select="price"/></td>
                    </tr>
                </xsl:for-each>
            </table>
        </xsl:if>

        <p class="back"><a href="/view/orders">&#8592; Back to orders</a></p>
    </xsl:template>
</xsl:stylesheet>