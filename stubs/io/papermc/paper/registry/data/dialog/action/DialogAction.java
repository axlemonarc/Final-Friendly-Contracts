package io.papermc.paper.registry.data.dialog.action;
public interface DialogAction { static CustomClickAction customClick(DialogActionCallback c, net.kyori.adventure.text.event.ClickCallback.Options o){return null;} interface CustomClickAction extends DialogAction {} }
