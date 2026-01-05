package su.nightexpress.nightcore.util.text.tag.impl;

import su.nightexpress.nightcore.util.text.tag.api.SimpleTag;

public class ResetTag extends SimpleTag {
   public static final String NAME = "reset";

   public ResetTag() {
      super("reset", new String[]{"r"});
   }
}
