package com.hyzeria.enchants;

import com.hyzeria.enchants.commands.GKitCommand;
import com.hyzeria.enchants.customenchant.CustomEnchantHandler;
import com.hyzeria.enchants.event.ArmorListener;
import com.hyzeria.enchants.util.MongoDatabase;
import com.hyzeria.nucleus.Nucleus;
import com.hyzeria.nucleus.command.CommandHandler;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;

@Getter
public final class Enchants extends JavaPlugin {

    @Getter private static Enchants instance;

    private MongoDatabase mongoDatabase;

    private CustomEnchantHandler customEnchantHandler;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        mongoDatabase = new MongoDatabase(getConfig().getString("database"));

        customEnchantHandler = new CustomEnchantHandler();

        Nucleus.getInstance().getCommandHandler().registerClass(GKitCommand.class);

        Arrays.asList(
                new ArmorListener()
        ).forEach(listener -> getServer().getPluginManager().registerEvents(listener, this));
    }
}
