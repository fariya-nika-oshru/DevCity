package com.devcity.domain.factory;

import com.devcity.domain.composite.*;
import com.devcity.domain.model.ProjectDossier;
import com.devcity.domain.model.RoomType;
import com.devcity.domain.model.SkillMedal;
import java.util.List;

/**
 * Factory Method: Creates skill-shaped rooms (Server Room, Studio, Lab, Vault, Dojo, Garage, Trophy Hall)
 * with tailored furniture, terminals, and project/medal pedestals.
 */
public class RoomFactory {

    public static RoomComposite createRoom(RoomType type, String roomId, int roomIndex, List<ProjectDossier> projects, List<SkillMedal> medals, List<String> ownedCosmetics) {
        int xOffset = (roomIndex % 2) * 22;
        int yOffset = (roomIndex / 2) * 16;
        int width = 20;
        int height = 14;

        RoomComposite room;
        switch (type) {
            case SERVER_ROOM:
                room = buildServerRoom(roomId, xOffset, yOffset, width, height, projects);
                break;
            case STUDIO:
                room = buildStudio(roomId, xOffset, yOffset, width, height, projects);
                break;
            case LAB:
                room = buildLab(roomId, xOffset, yOffset, width, height, projects);
                break;
            case VAULT:
                room = buildVault(roomId, xOffset, yOffset, width, height, projects);
                break;
            case DOJO:
                room = buildDojo(roomId, xOffset, yOffset, width, height, projects);
                break;
            case GARAGE:
                room = buildGarage(roomId, xOffset, yOffset, width, height, projects);
                break;
            case TROPHY_HALL:
            default:
                room = buildTrophyHall(roomId, xOffset, yOffset, width, height, medals);
                break;
        }

        // Inject cosmetic items bought with coins into the first room
        if (roomIndex == 0 && ownedCosmetics != null) {
            int cx = xOffset + 15;
            for (String cosmetic : ownedCosmetics) {
                if ("cosmetic_arcade".equals(cosmetic)) {
                    room.addComponent(new FurnitureItem(roomId + "-cosmetic-arcade", "Retro Arcade Cabinet", "Cosmetic flex bought with competition coins!", cx, yOffset + 10, "cosmetic_arcade", true));
                    cx -= 3;
                } else if ("cosmetic_neon_bonsai".equals(cosmetic)) {
                    room.addComponent(new FurnitureItem(roomId + "-cosmetic-bonsai", "Cyber Neon Bonsai", "Bioluminescent pixel bonsai tree for chill coding.", cx, yOffset + 10, "cosmetic_bonsai", true));
                    cx -= 3;
                } else if ("cosmetic_coffee_bar".equals(cosmetic)) {
                    room.addComponent(new FurnitureItem(roomId + "-cosmetic-coffee", "Espresso Pixel Bar", "Fuels late-night hackathon sprints.", cx, yOffset + 10, "cosmetic_coffee", true));
                    cx -= 3;
                }
            }
        }
        return room;
    }

    private static RoomComposite buildServerRoom(String id, int x, int y, int w, int h, List<ProjectDossier> projects) {
        RoomComposite room = new RoomComposite(id, "Backend Server Room", RoomType.SERVER_ROOM, x, y, w, h, "floor_hardwood", "wall_stone");
        room.addComponent(new FurnitureItem(id + "-server-rack", "Database Server Rack", "High-throughput PostgreSQL & Redis cluster node", x + 3, y + 2, "server_rack", true));
        room.addComponent(new FurnitureItem(id + "-workbench", "Architecture Workbench", "Blueprints of microservices and REST API routes", x + 11, y + 2, "workbench", true));
        room.addComponent(new TerminalConsole(id + "-terminal", "Score & Level Console", "Inspect Consistency, Breadth, Depth & Teamwork breakdown", x + 16, y + 2, "terminal_screen", "SCORE_BREAKDOWN"));

        addProjectPedestals(room, id, x, y, RoomType.SERVER_ROOM, "pedestal_blue", projects);
        return room;
    }

    private static RoomComposite buildStudio(String id, int x, int y, int w, int h, List<ProjectDossier> projects) {
        RoomComposite room = new RoomComposite(id, "Frontend & UX Studio", RoomType.STUDIO, x, y, w, h, "floor_tile_light", "wall_paint_purple");
        room.addComponent(new FurnitureItem(id + "-easel", "Design Canvas & Easel", "Color palettes, typography scales, and CSS animations", x + 3, y + 2, "easel", true));
        room.addComponent(new FurnitureItem(id + "-dual-monitors", "Dual 4K Workstation", "Figma UI prototyping and Canvas hot reload", x + 12, y + 2, "dual_monitors", true));

        addProjectPedestals(room, id, x, y, RoomType.STUDIO, "pedestal_pink", projects);
        return room;
    }

    private static RoomComposite buildLab(String id, int x, int y, int w, int h, List<ProjectDossier> projects) {
        RoomComposite room = new RoomComposite(id, "AI & ML Lab", RoomType.LAB, x, y, w, h, "floor_cyber_grid", "wall_dark_tech");
        room.addComponent(new FurnitureItem(id + "-hologram", "Neural Net Hologram", "Latent space embeddings and transformer attention weights", x + 3, y + 2, "hologram_pod", true));
        room.addComponent(new TerminalConsole(id + "-anticheat", "Anti-Cheat Audit Station", "Chain of Responsibility commit verification inspector", x + 16, y + 2, "terminal_ai", "ANTI_CHEAT_AUDIT"));

        addProjectPedestals(room, id, x, y, RoomType.LAB, "pedestal_green", projects);
        return room;
    }

    private static RoomComposite buildVault(String id, int x, int y, int w, int h, List<ProjectDossier> projects) {
        RoomComposite room = new RoomComposite(id, "Security & CTF Vault", RoomType.VAULT, x, y, w, h, "floor_cyber_grid", "wall_corrugated");
        room.addComponent(new FurnitureItem(id + "-cipher-rack", "Quantum Cipher Safe", "Zero-knowledge proofs, RSA keys & CTF flag archives", x + 3, y + 2, "vault_safe", true));
        room.addComponent(new TerminalConsole(id + "-ctf-term", "Packet Sniffer Terminal", "Live network telemetry & CTF challenge diagnostics", x + 15, y + 2, "terminal_ai", "ANTI_CHEAT_AUDIT"));

        addProjectPedestals(room, id, x, y, RoomType.VAULT, "pedestal_red", projects);
        return room;
    }

    private static RoomComposite buildDojo(String id, int x, int y, int w, int h, List<ProjectDossier> projects) {
        RoomComposite room = new RoomComposite(id, "CP & Algorithm Dojo", RoomType.DOJO, x, y, w, h, "floor_hardwood", "wall_dark_tech");
        room.addComponent(new FurnitureItem(id + "-tatami", "Algorithm Whiteboard", "Dynamic programming state transitions & segment trees", x + 3, y + 2, "dual_monitors", true));
        room.addComponent(new TerminalConsole(id + "-duel-board", "1v1 Duel & Streak Console", "Inspect green streak calendar and join 1v1 duels", x + 15, y + 2, "terminal_screen", "STREAK_AND_MEDALS"));

        addProjectPedestals(room, id, x, y, RoomType.DOJO, "pedestal_cyan", projects);
        return room;
    }

    private static RoomComposite buildGarage(String id, int x, int y, int w, int h, List<ProjectDossier> projects) {
        RoomComposite room = new RoomComposite(id, "Systems & DevOps Garage", RoomType.GARAGE, x, y, w, h, "floor_concrete", "wall_corrugated");
        room.addComponent(new FurnitureItem(id + "-docker-crate", "Container Shipping Crate", "Docker multi-stage builds and Kubernetes pod manifests", x + 3, y + 2, "docker_crate", true));
        room.addComponent(new FurnitureItem(id + "-pipeline-conveyor", "CI/CD Pipeline Belt", "Automated linting, test runners, and artifact publishing", x + 12, y + 2, "pipeline_conveyor", true));

        addProjectPedestals(room, id, x, y, RoomType.GARAGE, "pedestal_orange", projects);
        return room;
    }

    private static RoomComposite buildTrophyHall(String id, int x, int y, int w, int h, List<SkillMedal> medals) {
        RoomComposite room = new RoomComposite(id, "Trophy & Streak Hall", RoomType.TROPHY_HALL, x, y, w, h, "floor_marble", "wall_gold_trim");
        room.addComponent(new TerminalConsole(id + "-streak-wall", "Green Streak & Badges Wall", "View daily commit/problem-solving streak heatmap", x + 9, y + 2, "terminal_screen", "STREAK_AND_MEDALS"));
        room.addComponent(new TerminalConsole(id + "-memento", "Home Layout Snapshotter", "Memento pattern manager: save or revert apartment layout", x + 16, y + 2, "terminal_memento", "MEMENTO_SNAPSHOT"));

        int medalX = x + 3;
        if (medals != null) {
            for (SkillMedal m : medals) {
                room.addComponent(new TrophyPedestal(id + "-medal-" + m.getId(), m, medalX, y + 7, "trophy_" + m.getRarity().toLowerCase()));
                medalX += 4;
            }
        }
        return room;
    }

    private static void addProjectPedestals(RoomComposite room, String roomId, int x, int y, RoomType roomType, String defaultSprite, List<ProjectDossier> projects) {
        int projX = x + 5;
        if (projects != null) {
            for (ProjectDossier p : projects) {
                if (p.getRoomCategory() == roomType) {
                    room.addComponent(new ProjectPedestal(roomId + "-proj-" + p.getId(), p, projX, y + 6, p.isFeatured() ? "pedestal_gold" : defaultSprite));
                    projX += 5;
                }
            }
        }
    }
}
