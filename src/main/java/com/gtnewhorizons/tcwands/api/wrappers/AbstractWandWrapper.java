package com.gtnewhorizons.tcwands.api.wrappers;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import org.jetbrains.annotations.NotNull;

import com.gtnewhorizons.tcwands.api.WandType;
import com.gtnewhorizons.tcwands.api.wandinfo.WandDetails;
import com.gtnewhorizons.tcwands.api.wandinfo.WandProps;

import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.crafting.ShapedArcaneRecipe;
import thaumcraft.api.wands.WandRod;
import thaumcraft.common.config.ConfigItems;
import thaumcraft.common.items.wands.ItemWandCasting;

public abstract class AbstractWandWrapper {

    private final WandDetails wandDetails;
    private final WandProps wandProps;
    private final WandRod wandRod;

    private String research;
    /**
     * Item that will be used in recipe at the place of rod.
     */
    private ItemStack craftingRod;

    public AbstractWandWrapper(WandDetails wandDetails, WandProps wandProps) {
        this.wandDetails = wandDetails;
        this.wandProps = wandProps;

        WandRod wandRod = WandRod.rods.get(getRodName());

        if (wandRod == null) throw new NullPointerException(
                "Can't find provided wand rod with id: " + getRodName()
                        + ". Be careful to register your custom rod before creating recipes.");

        this.wandRod = wandRod;
        this.craftingRod = wandRod.getItem();
        this.research = wandRod.getResearch();
    }

    public ItemStack getItem(CapWrapper cap) {
        ItemStack wand = new ItemStack(ConfigItems.itemWandCasting);

        NBTTagCompound wandNbt = writeNBT(cap);

        wand.setTagCompound(wandNbt);
        if (ConfigItems.itemWandCasting instanceof ItemWandCasting wandCasting) {
            wandCasting.setRod(wand, wandRod);
        }
        wand.setItemDamage(getRecipeCost(cap));

        return wand;
    }

    public ShapedArcaneRecipe getRecipe(CapWrapper cap) {
        ItemStack wand = getItem(cap);
        AspectList vis = new AspectList();
        int cost = getRecipeCost(cap);
        for (Aspect a : Aspect.getPrimalAspects()) {
            vis.add(a, cost);
        }
        ItemStack conductor = wandDetails.conductor();
        String screw = wandDetails.tier().getScrew();
        ItemStack capItem = cap.getItem();
        return new ShapedArcaneRecipe(
                null,
                wand,
                vis,
                "XSC",
                "SRS",
                "CSX",
                'X',
                conductor,
                'S',
                screw,
                'C',
                capItem,
                'R',
                craftingRod);
    }

    protected NBTTagCompound writeNBT(CapWrapper cap) {
        NBTTagCompound wandNbt = new NBTTagCompound();
        wandNbt.setString("rod", getRodName());
        wandNbt.setString("cap", cap.getName());

        return wandNbt;
    }

    public int getRecipeCost(CapWrapper cap) {
        return wandProps.baseCost() + wandProps.capCost() * cap.getCostMultiplier();
    }

    public WandProps getProps() {
        return wandProps;
    }

    public WandDetails getDetails() {
        return wandDetails;
    }

    @NotNull
    public abstract WandType getType();

    public String getResearchName() {
        return research;
    }

    public void setResearch(String research) {
        this.research = research;
    }

    public void setCustomCraftingRod(ItemStack rod) {
        this.craftingRod = rod;
    }

    public ItemStack getCraftingRod() {
        return craftingRod;
    }

    public String getRodName() {
        return wandDetails.name();
    }
}
