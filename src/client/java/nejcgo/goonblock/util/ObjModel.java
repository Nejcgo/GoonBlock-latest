package nejcgo.goonblock.util;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class ObjModel {
    private record Vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz) {}
    private final List<Vertex> vertices = new ArrayList<>();

    public static ObjModel load(InputStream inputStream) {
        ObjModel model = new ObjModel();
        List<Vector3f> positions = new ArrayList<>();
        List<Vector2f> uvs = new ArrayList<>();
        List<Vector3f> normals = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) { // Yes, this is AI, do you expect me to do this shit?
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] t = line.split("\\s+");
                switch (t[0]) {
                    case "v" -> positions.add(new Vector3f(
                            Float.parseFloat(t[1]),
                            Float.parseFloat(t[2]),
                            Float.parseFloat(t[3])
                    ));
                    case "vt" -> uvs.add(new Vector2f(
                            Float.parseFloat(t[1]),
                            1.0f - Float.parseFloat(t[2]) // Flip V for Minecraft
                    ));
                    case "vn" -> normals.add(new Vector3f(
                            Float.parseFloat(t[1]),
                            Float.parseFloat(t[2]),
                            Float.parseFloat(t[3])
                    ));
                    case "f" -> {
                        int n = t.length - 1;
                        int[] vi = new int[n], vti = new int[n], vni = new int[n];
                        for (int i = 0; i < n; i++) {
                            String[] p = t[i + 1].split("/", -1);
                            int rawV = Integer.parseInt(p[0]);
                            vi[i] = rawV < 0 ? positions.size() + rawV : rawV - 1;

                            if (p.length > 1 && !p[1].isEmpty()) {
                                int rawVt = Integer.parseInt(p[1]);
                                vti[i] = rawVt < 0 ? uvs.size() + rawVt : rawVt - 1;
                            } else {
                                vti[i] = -1;
                            }

                            if (p.length > 2 && !p[2].isEmpty()) {
                                int rawVn = Integer.parseInt(p[2]);
                                vni[i] = rawVn < 0 ? normals.size() + rawVn : rawVn - 1;
                            } else {
                                vni[i] = -1;
                            }
                        }

                        // Feed faces as QUADS (4 vertices per polygon) to match Minecraft's pipeline
                        if (n == 4) {
                            // Quad: feed 0, 1, 2, 3 directly
                            for (int k : new int[]{0, 1, 2, 3}) {
                                addVertex(model, positions, uvs, normals, vi[k], vti[k], vni[k]);
                            }
                        } else if (n == 3) {
                            // Triangle: repeat the last vertex (0, 1, 2, 2) to form a degenerate quad
                            for (int k : new int[]{0, 1, 2, 2}) {
                                addVertex(model, positions, uvs, normals, vi[k], vti[k], vni[k]);
                            }
                        } else if (n > 4) {
                            // General n-gon fan: split into quads / degenerate quads
                            for (int i = 1; i < n - 1; i++) {
                                int[] tri = {0, i, i + 1, i + 1};
                                for (int k : tri) {
                                    addVertex(model, positions, uvs, normals, vi[k], vti[k], vni[k]);
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return model;
    }

    private static void addVertex(ObjModel model, List<Vector3f> positions, List<Vector2f> uvs, List<Vector3f> normals,
                                  int vi, int vti, int vni) {
        Vector3f pos = positions.get(vi);
        Vector2f uv = vti >= 0 ? uvs.get(vti) : new Vector2f(0, 0);
        Vector3f nor = vni >= 0 ? normals.get(vni) : new Vector3f(0, 1, 0);
        model.vertices.add(new Vertex(pos.x, pos.y, pos.z, uv.x, uv.y, nor.x, nor.y, nor.z));
    }

    public void render(Matrix4f matrix, VertexConsumer buffer, int light, int overlay, int color) {
        int a = (color >> 24) & 0xFF, r = (color >> 16) & 0xFF, g = (color >> 8) & 0xFF, b = color & 0xFF;

        Matrix3f normalMatrix = new Matrix3f();
        matrix.get3x3(normalMatrix).invert().transpose();
        Vector3f transformedNormal = new Vector3f();

        for (Vertex v : vertices) {
            normalMatrix.transform(v.nx, v.ny, v.nz, transformedNormal).normalize();

            buffer.addVertex(matrix, v.x, v.y, v.z)
                    .setColor(r, g, b, a)
                    .setUv(v.u, v.v)
                    .setOverlay(overlay)
                    .setLight(light)
                    .setNormal(transformedNormal.x, transformedNormal.y, transformedNormal.z);
        }
    }
}