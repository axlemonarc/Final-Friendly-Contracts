package net.kyori.adventure.text;
import net.kyori.adventure.text.format.*;
public interface Component { static TextComponent text(String s, TextColor c){return null;} TextColor color(); Component color(TextColor c);
 Component decoration(TextDecoration d, boolean on); java.util.List<Component> children(); Component children(java.util.List<? extends Component> l); }
