/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.catalina.connector;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.junit.Assert;
import org.junit.Test;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.startup.TomcatBaseTest;
import org.apache.tomcat.util.buf.ByteChunk;

public class TestRequestGetContextPath extends TomcatBaseTest {

    @Test
    public void testDoubleSlashBeforeContextPath() throws Exception {
        doTest("//ctx/x", "//ctx");
    }

    @Test
    public void testDoubleSlashInsideContextPath() throws Exception {
        doTest("/ctx//x", "/ctx");
    }

    /*
     * A long run of '/' before the context path used to make each candidate
     * prefix end at the next '/', so getContextPath() normalized the URI once
     * per slash.
     */
    @Test(timeout = 30000)
    public void testLongSlashRunBeforeContextPath() throws Exception {
        StringBuilder slashes = new StringBuilder();
        for (int i = 0; i < 4000; i++) {
            slashes.append('/');
        }
        doTest(slashes + "ctx/x", slashes + "ctx");
    }


    private void doTest(String uri, String expected) throws Exception {
        Tomcat tomcat = getTomcatInstance();

        Context ctx = tomcat.addContext("/ctx", null);
        Tomcat.addServlet(ctx, "cp", new ContextPathServlet());
        ctx.addServletMappingDecoded("/*", "cp");

        tomcat.start();

        ByteChunk res = new ByteChunk();
        int rc = getUrl("http://localhost:" + getPort() + uri, res, null);
        Assert.assertEquals(HttpServletResponse.SC_OK, rc);
        Assert.assertEquals(expected, res.toString());
    }


    private static class ContextPathServlet extends HttpServlet {

        private static final long serialVersionUID = 1L;

        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp)
                throws ServletException, IOException {
            resp.setContentType("text/plain");
            resp.setCharacterEncoding("UTF-8");
            resp.getWriter().print(req.getContextPath());
        }
    }
}
