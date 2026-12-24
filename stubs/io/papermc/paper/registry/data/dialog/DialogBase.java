package io.papermc.paper.registry.data.dialog;
public interface DialogBase { static Builder builder(net.kyori.adventure.text.Component t){return null;}
 interface Builder { Builder canCloseWithEscape(boolean b); Builder body(java.util.List<? extends io.papermc.paper.registry.data.dialog.body.DialogBody> l); Builder inputs(java.util.List<? extends io.papermc.paper.registry.data.dialog.input.DialogInput> l); DialogBase build(); } }
