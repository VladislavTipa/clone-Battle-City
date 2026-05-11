package com.battlecity.map;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class LevelLoader {

    public static Level load(int levelNumber) {
        String path = "/maps/level" + levelNumber + ".txt";
        try (InputStream is = LevelLoader.class.getResourceAsStream(path)) {
            if (is == null) throw new IOException("Map not found: " + path);
            return parse(is);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load level " + levelNumber, e);
        }
    }

    private static Level parse(InputStream is) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.isEmpty()) lines.add(line);
            }
        }

        int rows = lines.size();
        int cols = lines.get(0).length();
        TileType[][] tiles = new TileType[rows][cols];

        for (int r = 0; r < rows; r++) {
            String line = lines.get(r);
            for (int c = 0; c < Math.min(cols, line.length()); c++) {
                tiles[r][c] = TileType.fromChar(line.charAt(c));
            }
        }
        return new Level(tiles);
    }
}
