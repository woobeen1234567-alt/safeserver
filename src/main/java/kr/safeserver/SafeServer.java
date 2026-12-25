package kr.safeserver;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.io.File;
import java.io.IOException;

/**
 * - 크리퍼가 터져도 블록이 부서지지 않음 (플레이어/몹 피해는 그대로)
 * - 서버에 들어오면 5초 동안 저항 5 효과
 */
public class SafeServer extends JavaPlugin implements Listener {

    private YamlConfiguration settings;

    @Override
    public void onEnable() {
        loadSettings();
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("SafeServer 켜짐: 크리퍼 블록 보호 + 접속 시 저항 효과");
    }

    private void loadSettings() {
        getDataFolder().mkdirs();
        File f = new File(getDataFolder(), "settings.yml");
        settings = YamlConfiguration.loadConfiguration(f);
        settings.addDefault("creeper-no-block-damage", true);
        settings.addDefault("join-resistance.enabled", true);
        settings.addDefault("join-resistance.seconds", 5);
        settings.addDefault("join-resistance.level", 5);
        // true면 서버에 처음 들어온 순간(처음 접속한 플레이어)에만 효과를 줌
        settings.addDefault("join-resistance.first-join-only", false);
        settings.options().copyDefaults(true);
        try {
            settings.save(f);
        } catch (IOException ex) {
            getLogger().warning("settings.yml 저장 실패: " + ex.getMessage());
        }
    }

    /** 크리퍼 폭발이 블록을 부수지 못하게 (폭발 피해와 이펙트는 그대로) */
    @EventHandler
    public void onExplode(EntityExplodeEvent e) {
        if (settings.getBoolean("creeper-no-block-damage", true) && e.getEntity() instanceof Creeper) {
            e.blockList().clear();
        }
    }

    /** 접속하면 저항 효과 */
    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        if (!settings.getBoolean("join-resistance.enabled", true)) return;

        Player p = e.getPlayer();
        if (settings.getBoolean("join-resistance.first-join-only", false) && p.hasPlayedBefore()) return;

        int seconds = Math.max(1, settings.getInt("join-resistance.seconds", 5));
        int level = Math.max(1, settings.getInt("join-resistance.level", 5));

        // 접속 처리가 끝난 다음 틱에 적용
        Bukkit.getScheduler().runTaskLater(this, () -> {
            if (p.isOnline()) {
                p.addPotionEffect(new PotionEffect(
                        PotionEffectType.RESISTANCE, seconds * 20, level - 1, false, true, true));
            }
        }, 1L);
    }
}
