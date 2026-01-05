package su.nightexpress.nightcore.util.text;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.TextComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.util.Version;
import su.nightexpress.nightcore.util.text.tag.decorator.ColorDecorator;
import su.nightexpress.nightcore.util.text.tag.decorator.Decorator;
import su.nightexpress.nightcore.util.text.tag.decorator.GradientColorDecorator;

public class TextGroup implements ComponentBuildable {
   private final String name;
   private final List<ComponentBuildable> childrens;
   private final Set<Decorator> decorators;
   private ColorDecorator colorDecorator;
   private TextGroup parent;

   public TextGroup(@NotNull String name) {
      this.name = name;
      this.childrens = new ArrayList();
      this.decorators = new LinkedHashSet();
   }

   @NotNull
   public TextGroup createChildren(@NotNull String name) {
      TextGroup group = new TextGroup(name);
      group.parent = this;
      group.colorDecorator = this.colorDecorator;
      group.decorators.addAll(this.decorators);
      this.childrens.add(group);
      return group;
   }

   @NotNull
   public TextNode createNode() {
      TextNode node = new TextNode(this);
      this.childrens.add(node);
      return node;
   }

   public void addDecorator(@NotNull Decorator decorator) {
      if (decorator instanceof ColorDecorator) {
         ColorDecorator color = (ColorDecorator)decorator;
         this.colorDecorator = color;
      } else {
         this.decorators.add(decorator);
      }

   }

   public void clearDecorators() {
      this.colorDecorator = null;
      this.decorators.clear();
   }

   @NotNull
   public BaseComponent toComponent() {
      ComponentBuilder builder = new ComponentBuilder();
      ColorDecorator var3 = this.colorDecorator;
      if (var3 instanceof GradientColorDecorator) {
         GradientColorDecorator gradientDecorator = (GradientColorDecorator)var3;
         if (!gradientDecorator.isCreated()) {
            AtomicInteger length = new AtomicInteger(0);
            this.countLength(this, length);
            gradientDecorator.createGradient(length.get());
         }
      }

      this.childrens.forEach((child) -> {
         BaseComponent childComponent = child.toComponent();
         builder.append(childComponent);
      });
      return this.build(builder);
   }

   private BaseComponent build(@NotNull ComponentBuilder builder) {
      if (Version.isAtLeast(Version.MC_1_20_6)) {
         return builder.build();
      } else {
         TextComponent base = new TextComponent();
         if (!builder.getParts().isEmpty()) {
            List<BaseComponent> cloned = new ArrayList(builder.getParts());
            cloned.replaceAll(BaseComponent::duplicate);
            base.setExtra(cloned);
         }

         return base;
      }
   }

   private void countLength(@NotNull TextGroup parent, @NotNull AtomicInteger length) {
      Iterator var3 = parent.getChildrens().iterator();

      while(var3.hasNext()) {
         ComponentBuildable buildable = (ComponentBuildable)var3.next();
         if (buildable instanceof TextNode) {
            TextNode textNode = (TextNode)buildable;
            length.addAndGet(textNode.textLength());
         }

         if (buildable instanceof TextGroup) {
            TextGroup textGroup = (TextGroup)buildable;
            if (textGroup.getColor() == this.colorDecorator) {
               this.countLength(textGroup, length);
            }
         }
      }

   }

   @NotNull
   public String getName() {
      return this.name;
   }

   @Nullable
   public TextGroup getParent() {
      return this.parent;
   }

   @Nullable
   public ColorDecorator getColor() {
      return this.colorDecorator;
   }

   @NotNull
   public Set<Decorator> getDecorators() {
      return this.decorators;
   }

   @NotNull
   public List<ComponentBuildable> getChildrens() {
      return this.childrens;
   }
}
