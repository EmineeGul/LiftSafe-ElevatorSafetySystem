package com.liftsafe.izleme;

import com.fasterxml.jackson.databind.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

final class CiVerileri {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static String env(String key) { return System.getenv().getOrDefault("LIFTSAFE_"+key,"").strip(); }
    private static final String JOB = "/job/LiftSafe-CI-CD/";
    interface Transport { HttpURLConnection open(URI uri) throws IOException; }
    record Client(String base,String auth,long until,Transport transport) {
        Client(String base,String auth,long until) {
            this(base,auth,until,uri -> (HttpURLConnection)uri.toURL().openConnection());
        }
        byte[] get(String path,int limit) throws IOException {
            long left = (until-System.nanoTime())/1000000;
            if (left<=0) throw new IOException();
            var c = transport.open(URI.create(base+path));
            try {
                c.setUseCaches(false);
                c.setInstanceFollowRedirects(false);
                c.setConnectTimeout((int)Math.min(900,left));
                c.setReadTimeout((int)Math.min(1500,left));
                c.setRequestMethod("GET");
                if (!auth.isEmpty()) c.setRequestProperty("Authorization",auth);
                if (c.getResponseCode()!=200 || c.getContentLengthLong()>limit) throw new IOException();
                try (var in = c.getInputStream(); var out = new ByteArrayOutputStream()) {
                    byte[] buf = new byte[8192];
                    for (int n; (n=in.read(buf))!=-1;) {
                        if (out.size()+n>limit || System.nanoTime()>until) throw new IOException();
                        out.write(buf,0,n);
                    }
                    return out.toByteArray();
                }
            } finally { c.disconnect(); }
        }
        JsonNode json(String path) {
            try { return JSON.readTree(get(path,1048576)); }
            catch (Exception ignored) { return JSON.nullNode(); }
        }
    }

    static Object github() {
        String repo = env("GITHUB_REPO"), token = env("GITHUB_TOKEN"), hook = env("GITHUB_HOOK_ID");
        if (!repo.matches("[a-zA-Z0-9_-]+/[a-zA-Z0-9_.-]+") || repo.endsWith("/..") || repo.endsWith("/.")) return null;
        var client = new Client("https://api.github.com/repos/"+repo,token.isBlank()?"":"Bearer "+token,
            System.nanoTime()+5000000000L);
        return github(client,repo,hook,!token.isBlank());
    }

    static Object github(Client client,String repo,String hook,boolean authenticated) {
        var data = new HashMap<String,Object>();
        if (client.json("").path("full_name").asText().equalsIgnoreCase(repo)) data.put("repo",repo);
        if (hook.matches("[0-9]+") && authenticated) {
            String path = "/hooks/"+hook;
            var active = client.json(path).path("active");
            if (active.isBoolean()) data.put("active",active.asBoolean());
            var last = client.json(path+"/deliveries?per_page=1").path(0);
            if (last.path("status_code").isInt()) data.put("code",last.get("status_code").asInt());
            if (last.hasNonNull("delivered_at")) data.put("date",last.get("delivered_at").asText());
        }
        return data;
    }

    private static boolean sensitive(String value) {
        return value.matches("(?i).*(password|secret|token|bearer|gh[pousr]_|github_pat_|eyJ[A-Za-z0-9_-]+[.]).*")
            || (!env("JENKINS_TOKEN").isEmpty() && value.contains(env("JENKINS_TOKEN")));
    }

    static Object jenkins() {
        String base = env("JENKINS_URL").replaceAll("/+$","");
        if (base.isEmpty()) return null;
        URI uri = URI.create(base);
        if (uri.getHost()==null || uri.getUserInfo()!=null || uri.getQuery()!=null || uri.getFragment()!=null) return null;
        if (!"https".equals(uri.getScheme()) && !("http".equals(uri.getScheme()) &&
            Set.of("localhost","127.0.0.1","[::1]").contains(uri.getHost()))) return null;
        String user = env("JENKINS_USER"), token = env("JENKINS_TOKEN");
        if (user.isEmpty()!=token.isEmpty()) return null;
        String auth = token.isEmpty() ? "" : "Basic "+Base64.getEncoder().encodeToString(
            (user+":"+token).getBytes(StandardCharsets.UTF_8));
        var client = new Client(base+JOB,auth,System.nanoTime()+8000000000L);
        return jenkins(client);
    }

    static Object jenkins(Client client) {
        String tree = "builds[number,timestamp,duration,result,building,artifacts[relativePath],actions[causes[_class],lastBuiltRevision[SHA1,branch[name]]]]{0,6}";
        var builds = client.json("api/json?tree="+URLEncoder.encode(tree,StandardCharsets.UTF_8)).path("builds");
        if (!builds.isArray()) return null;
        var rows = new ArrayList<Map<String,Object>>();
        Set<Integer> seen = new HashSet<>();
        int completed=0, success=0;
        for (var b : builds) {
            int n = b.path("number").asInt();
            if (n<=0 || !seen.add(n) || rows.size()==6) continue;
            var row = new HashMap<String,Object>();
            rows.add(row);
            row.put("number",n);
            if (b.hasNonNull("timestamp")) row.put("date",b.get("timestamp").asLong());
            String result = b.path("building").asBoolean() ? "IN_PROGRESS" : b.path("result").asText("");
            row.put("pipeline",result);
            if (Set.of("SUCCESS","UNSTABLE","FAILURE","ABORTED").contains(result)) {
                completed++;
                if (result.equals("SUCCESS")) success++;
                if (b.hasNonNull("duration")) row.put("duration",b.get("duration").asLong());
            }
            for (var a : b.path("actions")) {
                var rev = a.path("lastBuiltRevision");
                String sha = rev.path("SHA1").asText(), branch = rev.path("branch").path(0).path("name").asText();
                if (sha.matches("[0-9a-fA-F]{40,64}")) row.put("commit",sha.substring(0,12));
                if (!sensitive(branch) && branch.matches("[a-zA-Z0-9_./-]{1,100}")) row.put("branch",branch);
                for (var cause : a.path("causes")) {
                    String type = cause.path("_class").asText();
                    if (type.endsWith("GitHubPushCause")) row.put("trigger","GitHub push");
                    if (type.endsWith("UserIdCause")) row.putIfAbsent("trigger","Elle");
                    if (type.endsWith("SCMTriggerCause")) row.putIfAbsent("trigger","SCM");
                    if (type.endsWith("TimerTriggerCause")) row.putIfAbsent("trigger","Zamanlayıcı");
                }
            }
            String path = n+"/";
            var tests = client.json(path+"testReport/api/json?tree=passCount,failCount,skipCount");
            if (tests.path("passCount").isIntegralNumber() && tests.path("failCount").isIntegralNumber()
                    && tests.path("skipCount").isIntegralNumber()) {
                int pass=tests.get("passCount").asInt(), fail=tests.get("failCount").asInt(), skip=tests.get("skipCount").asInt();
                row.put("passed",pass);
                row.put("failed",fail);
                row.put("skipped",skip);
                row.put("test",fail>0 ? "FAILURE" : skip>0 ? "SKIPPED" : pass>0 ? "SUCCESS" : "");
            }
            var stages = new ArrayList<Map<String,Object>>();
            var compile = new ArrayList<String>();
            for (var s : client.json(path+"wfapi/describe").path("stages")) {
                String name=s.path("name").asText(), status=s.path("status").asText();
                if (sensitive(name) || !name.matches("[\\p{L}0-9 _().-]{1,90}") || !status.matches("[A-Z_]{1,32}")) continue;
                var stage = new HashMap<String,Object>();
                stage.put("name",name);
                stage.put("status",status);
                if (s.hasNonNull("durationMillis")) stage.put("duration",s.get("durationMillis").asLong());
                stages.add(stage);
                if (name.equals("Backend paketini oluştur") || name.equals("Frontend üretim derlemesini oluştur"))
                    compile.add(status);
                if (name.equalsIgnoreCase("Deploy")) row.put("deploy",status);
                if (stages.size()==50) break;
            }
            row.put("stages",stages);
            if (compile.contains("FAILED") || compile.contains("FAILURE")) row.put("build","FAILURE");
            else if (compile.size()==2 && compile.stream().allMatch("SUCCESS"::equals)) row.put("build","SUCCESS");
            else if (!compile.isEmpty()) row.put("build",compile.stream().filter(v -> !v.equals("SUCCESS")).findFirst().orElse(""));
            for (var artifact : b.path("artifacts")) {
                String file = artifact.path("relativePath").asText();
                if (!Set.of("backend/target/site/jacoco/jacoco.xml","target/site/jacoco/jacoco.xml","jacoco.xml").contains(file)) continue;
                try { row.put("coverage",KaliteRaporu.coverage(client.get(path+"artifact/"+file,8388608))); }
                catch (Exception ignored) { }
                break;
            }
        }
        var data = new HashMap<String,Object>();
        data.put("rows",rows);
        if (completed>0) data.put("rate",100.0*success/completed);
        return data;
    }
}