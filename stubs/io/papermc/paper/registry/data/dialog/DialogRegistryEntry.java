package io.papermc.paper.registry.data.dialog;
public interface DialogRegistryEntry { interface Builder extends io.papermc.paper.registry.RegistryBuilder<io.papermc.paper.dialog.Dialog> { Builder base(DialogBase b); Builder type(io.papermc.paper.registry.data.dialog.type.DialogType t); } }
