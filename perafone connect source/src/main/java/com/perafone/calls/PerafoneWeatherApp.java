package com.perafone.calls;

import dev.cinebloco.client.peraos.App;
import dev.cinebloco.client.peraos.Tela;
import net.minecraft.resources.ResourceLocation;

/** Shows actual Minecraft weather and the portion of the coming week already scheduled by the world. */
public final class PerafoneWeatherApp extends App {
    private static final long TICKS_PER_DAY = 24_000L;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int MUTED = 0xFF9EB0C2;
    private static final int UNKNOWN = 0xFF263442;
    private int refreshTicks;

    @Override public String id() { return "perafone_weather"; }
    @Override public String nome() { return "World Weather"; }
    @Override public ResourceLocation icone() {
        return ResourceLocation.fromNamespaceAndPath(PerafoneCalls.MOD_ID, "textures/app/icons/weather.png");
    }
    @Override public int fundo() { return 0xFF111A24; }
    @Override public boolean barraEscura() { return true; }

    @Override
    public void abriu() {
        PerafoneCalls.sendAction(6, null, "");
        requestForecast();
    }

    @Override public void fechou() { PerafoneCalls.sendAction(7, null, ""); }

    @Override
    public void tick() {
        if (++refreshTicks >= 100) {
            refreshTicks = 0;
            requestForecast();
        }
    }

    private static void requestForecast() {
        PerafoneCalls.sendAction(12, null, "");
    }

    @Override
    public void desenhar(Tela t, int x, int y, int w, int h, int mouseX, int mouseY, float partialTick) {
        int pad = Math.max(4, w / 22);
        t.texto("World Weather", x + pad, y + 8, WHITE, 0.95F);
        t.ret(x + pad, y + 30, Math.max(1, w - pad * 2), 1, 0xFF344657);

        if (!WeatherClientState.available) {
            t.texto("Join a world to load", x + pad, y + 42, MUTED, 0.78F);
            t.texto("its Minecraft weather.", x + pad, y + 55, MUTED, 0.78F);
            return;
        }

        long today = Math.floorDiv(WeatherClientState.dayTime, TICKS_PER_DAY);
        long ticksIntoDay = Math.floorMod(WeatherClientState.dayTime, TICKS_PER_DAY);
        t.texto("MC day " + today + " · " + weatherName(WeatherClientState.weather), x + pad, y + 39, WHITE, 0.78F);
        if (!WeatherClientState.cycle) {
            t.texto("Weather cycle off · stays this way", x + pad, y + 51, 0xFF91D6AA, 0.66F);
        } else if (WeatherClientState.knownTicks > 0) {
            long hours = Math.max(1, Math.round(WeatherClientState.knownTicks / 1_000.0));
            t.texto("World timer: about " + hours + " MC hour(s)", x + pad, y + 51, 0xFF91D6AA, 0.66F);
        } else {
            t.texto("Future weather is not scheduled yet", x + pad, y + 51, MUTED, 0.66F);
        }

        int rowTop = y + 62;
        int availableHeight = Math.max(7, h - 68);
        int rowHeight = Math.max(9, availableHeight / 7);
        for (int day = 0; day < 7; day++) {
            String label = day == 0 ? "Today" : "+" + day + " day";
            String status = forecastFor(day, ticksIntoDay);
            int color = colorFor(status);
            int rowY = rowTop + day * rowHeight;
            t.arred(x + pad, rowY, Math.max(1, w - pad * 2), Math.max(8, rowHeight - 1), 3, UNKNOWN);
            t.texto(label, x + pad + 4, rowY + Math.max(1, (rowHeight - 9) / 2), MUTED, 0.67F);
            t.texto(status, x + w - pad - Math.max(40, (w - pad * 2) / 2),
                    rowY + Math.max(1, (rowHeight - 9) / 2), color, 0.67F);
        }
    }

    private static String forecastFor(int day, long ticksIntoDay) {
        if (!WeatherClientState.cycle) return weatherName(WeatherClientState.weather).toUpperCase();
        long known = Math.max(0, WeatherClientState.knownTicks);
        long dayStart = day == 0 ? 0 : day * TICKS_PER_DAY - ticksIntoDay;
        long dayLength = day == 0 ? TICKS_PER_DAY - ticksIntoDay : TICKS_PER_DAY;
        if (known >= dayStart + dayLength) return weatherName(WeatherClientState.weather).toUpperCase();
        if (known > dayStart) return "PARTIAL";
        if (day == 0) return "NOW";
        return "UNKNOWN";
    }

    private static String weatherName(String value) {
        return switch (value) {
            case "thunder" -> "Storm";
            case "rain" -> "Rain";
            default -> "Clear";
        };
    }

    private static int colorFor(String value) {
        if ("CLEAR".equals(value)) return 0xFF91D6AA;
        if ("RAIN".equals(value)) return 0xFF9CCBFF;
        if ("STORM".equals(value)) return 0xFFD0A7FF;
        if ("NOW".equals(value)) return 0xFF91D6AA;
        if ("VARIABLE".equals(value) || "PARTIAL".equals(value)) return 0xFFFFD78A;
        return 0xFFCAD4DE;
    }
}

final class WeatherClientState {
    static boolean available;
    static long dayTime;
    static String weather = "clear";
    static boolean cycle = true;
    static long knownTicks;

    private WeatherClientState() { }

    static void receive(String dimension, String text) {
        try {
            String[] parts = text.split(";", 4);
            if (parts.length != 4) return;
            dayTime = Long.parseLong(parts[0]);
            weather = switch (parts[1]) {
                case "rain", "thunder" -> parts[1];
                default -> "clear";
            };
            cycle = Boolean.parseBoolean(parts[2]);
            knownTicks = Long.parseLong(parts[3]);
            available = true;
        } catch (RuntimeException ignored) { }
    }
}
