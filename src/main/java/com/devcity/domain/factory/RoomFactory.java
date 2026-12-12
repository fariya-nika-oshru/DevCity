package com.devcity.domain.factory;

import com.devcity.domain.composite.*;
import com.devcity.domain.model.ProjectDossier;
import com.devcity.domain.model.RoomType;
import com.devcity.domain.model.VisualWorkItem;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Factory Method: Builds each field-appropriate room with matching furniture,
 * 3-row Project Shelves (adding extra shelves whenever projects > 3),
 * and Visual Work walls (posters & postcards) for Design rooms.
 */
public class RoomFactory {

    public static RoomComposite createRoom(RoomType type, String roomId, int roomIndex,
                                           List<ProjectDossier> allProjects,
                                           List<VisualWorkItem> visualWorks) {
        int xOffset = (roomIndex % 2) * 22;
        int yOffset = (roomIndex / 2) * 16;
        int width = 20;
        int height = 14;

        RoomComposite room = buildBaseRoom(type, roomId, xOffset, yOffset, width, height);

        // Filter projects belonging to this room's field
        List<ProjectDossier> roomProjects = allProjects == null ? List.of() :
                allProjects.stream()
                        .filter(p -> p.getRoomCategory() == type)
                        .collect(Collectors.toList());

        // Populate shelves: 3 rows per shelf, adding extra shelves if > 3 projects
        int shelfIndex = 1;
        ShelfComposite currentShelf = new ShelfComposite(roomId + "-shelf-1", 1, xOffset + 4, yOffset + 6);
        int rowInShelf = 1;

        for (ProjectDossier proj : roomProjects) {
            if (rowInShelf > 3) {
                room.addShelf(currentShelf);
                shelfIndex++;
                currentShelf = new ShelfComposite(roomId + "-shelf-" + shelfIndex, shelfIndex, xOffset + 4 + ((shelfIndex - 1) * 6), yOffset + 6);
                rowInShelf = 1;
            }
            currentShelf.addRow(new ShelfRowComposite(
                    roomId + "-shelf-" + shelfIndex + "-row-" + rowInShelf,
                    rowInShelf,
                    proj,
                    currentShelf.getX(),
                    currentShelf.getY() + rowInShelf
            ));
            rowInShelf++;
        }

        // Always attach at least 1 shelf per room
        room.addShelf(currentShelf);

        // For Creative Design Rooms, display posters and postcards on the gallery wall
        if (type == RoomType.CREATIVE_ROOM && visualWorks != null) {
            int vx = xOffset + 4;
            for (VisualWorkItem item : visualWorks) {
                room.addVisualWork(new VisualWorkObject(roomId + "-vis-" + item.getId(), item, vx, yOffset + 2));
                vx += 4;
            }
        }

        return room;
    }

    private static RoomComposite buildBaseRoom(RoomType type, String id, int x, int y, int w, int h) {
        RoomComposite room;
        switch (type) {
            case LAB:
                room = new RoomComposite(id, "ML Lab", type, x, y, w, h, "floor_cyber_grid", "wall_dark_tech");
                room.addComponent(new FurnitureItem(id + "-gpu", "GPU Training Cluster", "8x H100 liquid-cooled tensor rig", x + 2, y + 2, "server_rack", true));
                room.addComponent(new FurnitureItem(id + "-holo", "Neural Net Hologram", "3D latent attention weights display", x + 10, y + 2, "hologram_pod", true));
                break;
            case RESEARCH_STUDY:
                room = new RoomComposite(id, "Research Study", type, x, y, w, h, "floor_hardwood", "wall_stone");
                room.addComponent(new FurnitureItem(id + "-board", "Proof & Paper Whiteboard", "LaTeX theorems, citations & experiment tables", x + 2, y + 2, "easel", true));
                room.addComponent(new FurnitureItem(id + "-desk", "Academic Archive Desk", "Peer-reviewed drafts & benchmark notebooks", x + 10, y + 2, "workbench", true));
                break;
            case DOJO:
                room = new RoomComposite(id, "Algorithm Dojo", type, x, y, w, h, "floor_hardwood", "wall_dark_tech");
                room.addComponent(new FurnitureItem(id + "-judge", "Local Judge Terminal", "Sub-millisecond C++/Java stress-testing rig", x + 2, y + 2, "dual_monitors", true));
                room.addComponent(new FurnitureItem(id + "-algo", "Complexity Chalkboard", "DP state transitions, segment trees & flow graphs", x + 10, y + 2, "workbench", true));
                break;
            case STUDIO:
                room = new RoomComposite(id, "Artistic Studio", type, x, y, w, h, "floor_tile_light", "wall_paint_purple");
                room.addComponent(new FurnitureItem(id + "-monitors", "Dual 4K Web Rig", "Live hot-reload DOM & Canvas shader station", x + 2, y + 2, "dual_monitors", true));
                room.addComponent(new FurnitureItem(id + "-easel", "Interactive Canvas Easel", "Motion curves, micro-interactions & tokens", x + 10, y + 2, "easel", true));
                break;
            case SERVER_ROOM:
                room = new RoomComposite(id, "Server & Database Room", type, x, y, w, h, "floor_concrete", "wall_stone");
                room.addComponent(new FurnitureItem(id + "-rack", "PostgreSQL & API Rack", "High-throughput replicated database cluster", x + 2, y + 2, "server_rack", true));
                room.addComponent(new FurnitureItem(id + "-bench", "Architecture Workbench", "Schema diagrams & distributed tracing console", x + 10, y + 2, "workbench", true));
                break;
            case CREATIVE_ROOM:
                room = new RoomComposite(id, "Creative Design Room", type, x, y, w, h, "floor_marble", "wall_paint_purple");
                room.addComponent(new FurnitureItem(id + "-draft", "UI/UX Drafting Table", "Figma wireframes, color palettes & grid layouts", x + 2, y + 2, "easel", true));
                room.addComponent(new FurnitureItem(id + "-studio-mac", "Color-Calibrated Display", "Photoshop, Illustrator & print proofing monitor", x + 10, y + 2, "dual_monitors", true));
                break;
            case MOBILE_LOUNGE:
                room = new RoomComposite(id, "Mobile Device Lounge", type, x, y, w, h, "floor_tile_light", "wall_stone");
                room.addComponent(new FurnitureItem(id + "-rig", "Multi-Device Test Rig", "iOS, Android & foldable emulator rack", x + 2, y + 2, "dual_monitors", true));
                break;
            case GAME_WORKSHOP:
                room = new RoomComposite(id, "Game Engine Workshop", type, x, y, w, h, "floor_cyber_grid", "wall_paint_purple");
                room.addComponent(new FurnitureItem(id + "-arcade", "Playtest Arcade DevKit", "60 FPS frame-time profiler & gamepad dock", x + 2, y + 2, "cosmetic_arcade", true));
                room.addComponent(new FurnitureItem(id + "-shader", "Shader & Physics Table", "PBR lighting, raymarching & collision meshes", x + 10, y + 2, "hologram_pod", true));
                break;
            case GARAGE:
                room = new RoomComposite(id, "DevOps & Cloud Garage", type, x, y, w, h, "floor_concrete", "wall_corrugated");
                room.addComponent(new FurnitureItem(id + "-docker", "Container Crate Stack", "Kubernetes manifests & multi-stage builds", x + 2, y + 2, "docker_crate", true));
                room.addComponent(new FurnitureItem(id + "-pipe", "CI/CD Conveyor Belt", "Automated build, test & canary rollout line", x + 10, y + 2, "pipeline_conveyor", true));
                break;
            case VAULT:
                room = new RoomComposite(id, "Security Vault", type, x, y, w, h, "floor_cyber_grid", "wall_corrugated");
                room.addComponent(new FurnitureItem(id + "-safe", "Hardware Key Safe", "Zero-trust certificates & cipher audit logs", x + 2, y + 2, "vault_safe", true));
                room.addComponent(new FurnitureItem(id + "-sniff", "Packet Sniffer Rig", "Traffic inspection & exploit sandbox", x + 10, y + 2, "terminal_ai", true));
                break;
            case HARDWARE_BENCH:
                room = new RoomComposite(id, "Hardware & Robotics Bench", type, x, y, w, h, "floor_concrete", "wall_stone");
                room.addComponent(new FurnitureItem(id + "-bench", "Soldering & Oscilloscope Desk", "ESP32, STM32 & PWM servo signal probes", x + 2, y + 2, "workbench", true));
                break;
            case COMMONS:
            default:
                room = new RoomComposite(id, "Open Source Commons", type, x, y, w, h, "floor_hardwood", "wall_gold_trim");
                room.addComponent(new FurnitureItem(id + "-pr", "Maintainer Triage Desk", "Release notes, contributor guides & issue boards", x + 2, y + 2, "dual_monitors", true));
                break;
        }
        return room;
    }
}
