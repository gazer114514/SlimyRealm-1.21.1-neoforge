package cn.blockforge.generated.neoforgeworneoforgewo.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 黏液外壳层：先绘制所有不透明部件（内核、眼睛、嘴巴、树皮等），
 * 再把贴图上带半透明像素的“史莱姆外壳”立方体用 entityTranslucent 单独重绘一遍。
 *
 * 哪些立方体算外壳不靠猜：直接读取 geo 模型 JSON 里每个立方体的 UV，
 * 再采样对应贴图区域的 alpha 通道——多数像素是半透明的，就走透明层。
 * 这样幼崽（外壳骨骼叫“史莱姆”）、森林成体（“史莱姆身体”）、
 * 以及用户新改的树桩／沙漠模型（外壳与五官合并在同一根骨骼里）都能正确渲染。
 */
public final class SlimeShellLayer<T extends GeoAnimatable> extends GeoRenderLayer<T> {
    /** 只有这些名字的骨骼才可能包含半透明外壳部件（多外壳模型会编号：slime_shell_2、slime_shell_3…）。 */
    private static final Set<String> SHELL_BONE_NAMES = Set.of("史莱姆", "史莱姆身体", "风滚草", "slime_shell");

    private static boolean isShellBoneName(String name) {
        return SHELL_BONE_NAMES.contains(name) || name.startsWith("slime_shell");
    }

    /** 立方体分类缓存：模型路径|贴图路径|骨骼名#序号 -> 是否为半透明外壳。 */
    private static final Map<String, Boolean> CUBE_CLASSIFICATION_CACHE = new HashMap<>();
    private static final Map<ResourceLocation, AlphaMap> TEXTURE_ALPHA_CACHE = new HashMap<>();
    private static final Map<ResourceLocation, JsonObject> GEO_JSON_CACHE = new HashMap<>();
    private static final JsonObject BROKEN_JSON = new JsonObject();

    private boolean renderingShell;
    private ResourceLocation modelPath;
    private ResourceLocation texturePath;

    public SlimeShellLayer(GeoRenderer<T> renderer) {
        super(renderer);
    }

    /** 由渲染器在每次正式绘制前告知当前使用的模型与贴图。 */
    public void setSurfaces(ResourceLocation model, ResourceLocation texture) {
        this.modelPath = model;
        this.texturePath = texture;
    }

    /** 根据当前遍历阶段只绘制内部部件或外壳，保留 GeckoLib 的骨骼变换。 */
    public void renderCubesOfBone(PoseStack pose, GeoBone bone, VertexConsumer vertices,
                                  int light, int overlay, int color) {
        if (bone.isHidden()) {
            return;
        }
        List<GeoCube> cubes = bone.getCubes();
        if (cubes.isEmpty()) {
            return;
        }
        // 用户直接给的模型里外壳和五官常合并进任意骨骼（身体、触手等），
        // 所以每个立方体都按贴图 alpha 判定；只有判定不了的老式外壳骨骼才退化成"最大块"。
        boolean shellBone = isShellBoneName(bone.getName());
        for (int i = 0; i < cubes.size(); i++) {
            GeoCube cube = cubes.get(i);
            boolean shellCube = isTranslucentShellCube(bone, cube, i, shellBone);
            if (shellCube == this.renderingShell) {
                pose.pushPose();
                this.renderer.renderCube(pose, cube, vertices, light, overlay, color);
                pose.popPose();
            }
        }
    }

    @Override
    public void render(PoseStack pose, T animatable, BakedGeoModel model, RenderType renderType,
                       MultiBufferSource buffers, VertexConsumer vertices, float partialTick,
                       int light, int overlay) {
        if (renderType == null) {
            return;
        }
        this.texturePath = getTextureResource(animatable);

        // 让不透明内部先提交，透明外壳随后再绘制。
        if (buffers instanceof MultiBufferSource.BufferSource immediate) {
            immediate.endBatch(renderType);
        }

        RenderType shellType = renderType.isOutline()
                ? renderType
                : RenderType.entityTranslucent(this.texturePath);
        this.renderingShell = true;
        try {
            renderer.reRender(model, pose, buffers, animatable, shellType,
                    buffers.getBuffer(shellType), partialTick, light, overlay,
                    renderer.getRenderColor(animatable, partialTick, light).argbInt());
        } finally {
            this.renderingShell = false;
        }
    }

    /** 判断某个立方体是不是半透明外壳；老式外壳骨骼分析失败时退化为“体积最大的那块”。 */
    private boolean isTranslucentShellCube(GeoBone bone, GeoCube cube, int index, boolean shellBone) {
        boolean fallback = shellBone && isLargestCube(bone, cube);
        ResourceLocation model = this.modelPath;
        ResourceLocation texture = this.texturePath;
        if (model == null || texture == null) {
            return fallback;
        }
        String key = model + "|" + texture + "|" + bone.getName() + "#" + index;
        Boolean cached = CUBE_CLASSIFICATION_CACHE.get(key);
        if (cached == null) {
            cached = analyzeCube(model, texture, bone.getName(), index, fallback);
            CUBE_CLASSIFICATION_CACHE.put(key, cached);
        }
        return cached;
    }

    private static boolean isLargestCube(GeoBone bone, GeoCube cube) {
        double volume = volumeOf(cube);
        for (GeoCube other : bone.getCubes()) {
            if (volumeOf(other) > volume) {
                return false;
            }
        }
        return true;
    }

    private static double volumeOf(GeoCube cube) {
        var size = cube.size();
        return Math.abs(size.x * size.y * size.z);
    }

    /** 读取 geo JSON 中该立方体的各面 UV，并采样贴图 alpha：过半像素半透明则判定为外壳。 */
    private static boolean analyzeCube(ResourceLocation model, ResourceLocation texture,
                                       String boneName, int index, boolean fallback) {
        List<int[]> rects = readCubeFaceRects(model, boneName, index);
        if (rects == null || rects.isEmpty()) {
            return fallback;
        }
        AlphaMap alpha = TEXTURE_ALPHA_CACHE.computeIfAbsent(texture, SlimeShellLayer::loadAlpha);
        if (alpha.width <= 0 || alpha.height <= 0) {
            return fallback;
        }
        int painted = 0;
        int translucent = 0;
        for (int[] rect : rects) {
            for (int y = Math.max(0, rect[1]); y < Math.min(alpha.height, rect[3]); y++) {
                int row = y * alpha.width;
                for (int x = Math.max(0, rect[0]); x < Math.min(alpha.width, rect[2]); x++) {
                    int a = alpha.pixels[row + x];
                    if (a > 0) {
                        painted++;
                        if (a < 255) {
                            translucent++;
                        }
                    }
                }
            }
        }
        if (painted == 0) {
            return fallback;
        }
        return translucent * 2 >= painted;
    }

    private static final class AlphaMap {
        final int width;
        final int height;
        final int[] pixels;

        AlphaMap(int width, int height, int[] pixels) {
            this.width = width;
            this.height = height;
            this.pixels = pixels;
        }
    }

    private static AlphaMap loadAlpha(ResourceLocation texture) {
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(texture)) {
            BufferedImage image = ImageIO.read(in);
            if (image == null) {
                return new AlphaMap(0, 0, new int[0]);
            }
            int width = image.getWidth();
            int height = image.getHeight();
            int[] argb = image.getRGB(0, 0, width, height, null, 0, width);
            int[] alpha = new int[width * height];
            for (int i = 0; i < argb.length; i++) {
                alpha[i] = (argb[i] >>> 24) & 0xFF;
            }
            return new AlphaMap(width, height, alpha);
        } catch (Exception e) {
            return new AlphaMap(0, 0, new int[0]);
        }
    }

    /** 从 geo 模型 JSON 里找到 骨骼名#序号 对应立方体的所有面矩形（像素坐标）。 */
    private static List<int[]> readCubeFaceRects(ResourceLocation model, String boneName, int index) {
        JsonObject root = GEO_JSON_CACHE.computeIfAbsent(model, SlimeShellLayer::loadGeoJson);
        if (root == BROKEN_JSON) {
            return null;
        }
        try {
            JsonArray geometry = root.getAsJsonArray("minecraft:geometry");
            if (geometry == null) {
                return null;
            }
            for (JsonElement geometryEntry : geometry) {
                JsonArray bones = geometryEntry.getAsJsonObject().getAsJsonArray("bones");
                if (bones == null) {
                    continue;
                }
                List<int[]> rects = findBoneCubeRects(bones, boneName, index);
                if (rects != null) {
                    return rects;
                }
            }
        } catch (Exception ignored) {
            // 结构不认识时交给调用方的体积兜底规则。
        }
        return null;
    }

    /** 深度优先查找骨骼（用户直接给的模型是嵌套结构，转换过的则是带 parent 的平铺结构）。 */
    private static List<int[]> findBoneCubeRects(JsonArray bones, String boneName, int index) {
        for (JsonElement boneEntry : bones) {
            JsonObject boneObject = boneEntry.getAsJsonObject();
            if (boneName.equals(jsonString(boneObject, "name"))) {
                JsonArray cubes = boneObject.getAsJsonArray("cubes");
                if (cubes == null || index >= cubes.size()) {
                    return null;
                }
                return faceRects(cubes.get(index).getAsJsonObject());
            }
            JsonArray children = boneObject.getAsJsonArray("bones");
            if (children != null) {
                List<int[]> rects = findBoneCubeRects(children, boneName, index);
                if (rects != null) {
                    return rects;
                }
            }
        }
        return null;
    }

    private static JsonObject loadGeoJson(ResourceLocation model) {
        try (Reader reader = Minecraft.getInstance().getResourceManager().openAsReader(model)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (Exception e) {
            return BROKEN_JSON;
        }
    }

    /** 计算一个立方体六个面在贴图上占的像素矩形，兼容逐面手动 UV 和自动 UV 两种写法。 */
    private static List<int[]> faceRects(JsonObject cube) {
        List<int[]> rects = new ArrayList<>();
        JsonElement uvElement = cube.get("uv");
        JsonArray sizeArray = cube.getAsJsonArray("size");
        if (uvElement == null || sizeArray == null || sizeArray.size() < 3) {
            return rects;
        }
        if (uvElement.isJsonArray()) {
            JsonArray uv = uvElement.getAsJsonArray();
            if (uv.size() < 2) {
                return rects;
            }
            double u = uv.get(0).getAsDouble();
            double v = uv.get(1).getAsDouble();
            double width = sizeArray.get(0).getAsDouble();
            double height = sizeArray.get(1).getAsDouble();
            double depth = sizeArray.get(2).getAsDouble();
            // Blockbench 自动 UV 模板：east | north | west | south 一排，up、down 在上方。
            addRect(rects, u, v + depth, u + depth, v + depth + height);
            addRect(rects, u + depth, v + depth, u + depth + width, v + depth + height);
            addRect(rects, u + depth + width, v + depth, u + width + 2 * depth, v + depth + height);
            addRect(rects, u + width + 2 * depth, v + depth, u + 2 * width + 2 * depth, v + depth + height);
            addRect(rects, u + depth, v, u + depth + width, v + depth);
            addRect(rects, u + depth + width, v, u + 2 * depth + width, v + depth);
            return rects;
        }
        if (uvElement.isJsonObject()) {
            for (Map.Entry<String, JsonElement> face : uvElement.getAsJsonObject().entrySet()) {
                JsonObject faceObject = face.getValue().getAsJsonObject();
                JsonArray uv = faceObject.getAsJsonArray("uv");
                JsonArray uvSize = faceObject.getAsJsonArray("uv_size");
                if (uv == null || uvSize == null || uv.size() < 2 || uvSize.size() < 2) {
                    continue;
                }
                double u0 = uv.get(0).getAsDouble();
                double v0 = uv.get(1).getAsDouble();
                addRect(rects, u0, v0, u0 + uvSize.get(0).getAsDouble(), v0 + uvSize.get(1).getAsDouble());
            }
        }
        return rects;
    }

    private static void addRect(List<int[]> rects, double x0, double y0, double x1, double y1) {
        rects.add(new int[]{(int) Math.floor(Math.min(x0, x1)), (int) Math.floor(Math.min(y0, y1)),
                (int) Math.ceil(Math.max(x0, x1)), (int) Math.ceil(Math.max(y0, y1))});
    }

    private static String jsonString(JsonObject object, String key) {
        JsonElement element = object.get(key);
        return element == null ? null : element.getAsString();
    }
}
