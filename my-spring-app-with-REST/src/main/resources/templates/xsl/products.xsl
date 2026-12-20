<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="html" encoding="UTF-8" indent="yes"/>

    <xsl:template name="head">
        <head>
            <meta charset="UTF-8"/>
            <title>My Store — Products</title>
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

    <!-- Список продуктов -->
    <xsl:template match="products">
        <h1>Products</h1>
        <table>
            <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Price</th>
                <th>Category</th>
            </tr>
            <xsl:for-each select="product">
                <tr>
                    <td><xsl:value-of select="id"/></td>
                    <td>
                        <a href="/view/products/{id}">
                            <xsl:value-of select="name"/>
                        </a>
                    </td>
                    <td><xsl:value-of select="price"/></td>
                    <td>
                        <xsl:choose>
                            <xsl:when test="category/id">
                                <a href="/view/categories/{category/id}">
                                    <xsl:value-of select="category/name"/>
                                </a>
                            </xsl:when>
                            <xsl:otherwise>
                                <xsl:value-of select="category/name"/>
                            </xsl:otherwise>
                        </xsl:choose>
                    </td>
                </tr>
            </xsl:for-each>
        </table>
    </xsl:template>

    <!-- Один продукт -->
    <xsl:template match="product">
        <h1>Product: <xsl:value-of select="name"/></h1>
        <table>
            <tr><th>Field</th><th>Value</th></tr>
            <tr><td>ID</td><td><xsl:value-of select="id"/></td></tr>
            <tr><td>Name</td><td><xsl:value-of select="name"/></td></tr>
            <tr><td>Price</td><td><xsl:value-of select="price"/></td></tr>
            <tr>
                <td>Category</td>
                <td>
                    <xsl:choose>
                        <xsl:when test="category/id">
                            <a href="/view/categories/{category/id}">
                                <xsl:value-of select="category/name"/>
                            </a>
                        </xsl:when>
                        <xsl:otherwise>
                            <xsl:value-of select="category/name"/>
                        </xsl:otherwise>
                    </xsl:choose>
                </td>
            </tr>
        </table>
        <p class="back"><a href="/view/products">&#8592; Back to products</a></p>
    </xsl:template>
</xsl:stylesheet>