<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="html" encoding="UTF-8" indent="yes"/>

    <xsl:template name="head">
        <head>
            <meta charset="UTF-8"/>
            <title>My Store — Categories</title>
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

    <!-- Список категорий -->
    <xsl:template match="categories">
        <h1>Categories</h1>
        <table>
            <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Products</th>
            </tr>
            <xsl:for-each select="category">
                <tr>
                    <td><xsl:value-of select="id"/></td>
                    <td>
                        <a href="/view/categories/{id}">
                            <xsl:value-of select="name"/>
                        </a>
                    </td>
                    <td>
                        <xsl:value-of select="count(products/product)"/>
                    </td>
                </tr>
            </xsl:for-each>
        </table>
    </xsl:template>

    <!-- Одна категория -->
    <xsl:template match="category">
        <h1>Category: <xsl:value-of select="name"/></h1>
        <table>
            <tr><th>Field</th><th>Value</th></tr>
            <tr><td>ID</td><td><xsl:value-of select="id"/></td></tr>
            <tr><td>Name</td><td><xsl:value-of select="name"/></td></tr>
        </table>

        <xsl:if test="products/product">
            <h2>Products in this category</h2>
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

        <p class="back"><a href="/view/categories">&#8592; Back to categories</a></p>
    </xsl:template>
</xsl:stylesheet>