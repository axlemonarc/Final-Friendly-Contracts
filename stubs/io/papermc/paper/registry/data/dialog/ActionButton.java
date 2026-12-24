package io.papermc.paper.registry.data.dialog;
public interface ActionButton { static Builder builder(net.kyori.adventure.text.Component t){return null;} interface Builder { Builder action(io.papermc.paper.registry.data.dialog.action.DialogAction a); ActionButton build(); } }
