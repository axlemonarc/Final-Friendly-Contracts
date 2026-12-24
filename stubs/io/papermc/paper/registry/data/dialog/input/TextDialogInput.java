package io.papermc.paper.registry.data.dialog.input;
public interface TextDialogInput extends DialogInput { interface Builder { Builder maxLength(int n); TextDialogInput build(); } }
