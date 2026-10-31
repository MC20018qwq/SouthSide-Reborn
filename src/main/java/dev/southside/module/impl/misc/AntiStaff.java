package dev.southside.module.impl.misc;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.AddEntityEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.TextSetting;
import dev.southside.util.ChatUtil;
import java.util.ArrayList;
import java.util.Iterator;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class AntiStaff extends Module {
   public final ArrayList<String> staffNameList = new ArrayList<>();
   public final BooleanSetting autoHub = new BooleanSetting("Auto Hub", false);
   public final TextSetting hubCommand = new TextSetting("Hub Command", "返回大厅的命令", false, false, "", 1, "/hub");

   public AntiStaff() {
      super(Category.Misc, "AntiStaff");
      this.staffNameList.add("妖猫");
      this.staffNameList.add("Andrewkrist");
      this.staffNameList.add("BACs");
      this.staffNameList.add("CandyApostle");
      this.staffNameList.add("chunyi1");
      this.staffNameList.add("CuteXiaoYY");
      this.staffNameList.add("Davidsun");
      this.staffNameList.add("叼口仙气就飘飘");
      this.staffNameList.add("东海林皇");
      this.staffNameList.add("抖音_awa马原");
      this.staffNameList.add("斗战胜佛");
      this.staffNameList.add("枫萧林然");
      this.staffNameList.add("Fia9");
      this.staffNameList.add("Fruit_Candy");
      this.staffNameList.add("广告君A");
      this.staffNameList.add("呱太");
      this.staffNameList.add("Henglie");
      this.staffNameList.add("LamMolincen_");
      this.staffNameList.add("Jay__Chou");
      this.staffNameList.add("Kiana__24");
      this.staffNameList.add("枕上书、塑望月");
      this.staffNameList.add("流影只会嘤嘤嘤");
      this.staffNameList.add("绿豆奶");
      this.staffNameList.add("Magician");
      this.staffNameList.add("mc加载");
      this.staffNameList.add("MnamLeo_");
      this.staffNameList.add("Kuri_Turgut");
      this.staffNameList.add("七鹤さん");
      this.staffNameList.add("Qiiiiiii");
      this.staffNameList.add("qxtmlc99");
      this.staffNameList.add("圣上荣耀233");
      this.staffNameList.add("神坑之逗");
      this.staffNameList.add("霜月月OO");
      this.staffNameList.add("Skyfoy");
      this.staffNameList.add("Stellarcat");
      this.staffNameList.add("倘若两散不如两难");
      this.staffNameList.add("TempMono");
      this.staffNameList.add("无量域雪");
      this.staffNameList.add("小匪");
      this.staffNameList.add("小H");
      this.staffNameList.add("小军君、天使之翼");
      this.staffNameList.add("xPir4te_");
      this.staffNameList.add("虚空");
      this.staffNameList.add("枕上书、傲寒");
      this.staffNameList.add("枕上书、雪夜");
      this.staffNameList.add("枕上书、中二少年DL");
   }

   @EventTarget
   public void onAddEntity(AddEntityEvent addEntityEvent) {
      if (this.staffNameList.contains(addEntityEvent.entity.getDisplayName().getString())) {
         Object[] objs = new Object[]{138991776169143L, addEntityEvent.entity.getDisplayName().getString()};
         Object[] objs2 = new Object[]{83476882149184L, "Staff Detected!", new Object[0]};
         String str = "Staff Detected!";
         Object[] objs3 = (Object[])objs2[2];
         if (MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
            Object[] objs4 = new Object[]{str, 6303195427365L, objs3};
            MutableText mutableText2 = mutableText;
            ChatHud chatHud2 = chatHud;
            String str2 = "Staff Detected!";
            Object[] objs5 = (Object[])objs4[2];
            String str3 = str2;

            for (Object obj : objs5) {
               String str4;
               String str5;
               String str6;
               if (obj != null) {
                  String str7 = "\\{}";
                  str6 = obj.toString();
                  str5 = str7;
                  str4 = str3;
               } else {
                  str6 = "null";
                  str5 = "\\{}";
                  str4 = str3;
               }

               str3 = str4.replaceFirst(str5, str6);
            }

            chatHud2.addMessage(mutableText2.append(Text.literal(str3).setStyle(Style.EMPTY.withColor(Formatting.RED))));
         }

         objs2 = new Object[]{83476882149184L, "Staff Detected!", new Object[0]};
         Integer integer = 0;
         str = "Staff Detected!";
         objs3 = (Object[])objs2[2];
         if (MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud3 = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText3 = Text.empty().append(ChatUtil.chatPrefix);
            Object[] objs6 = new Object[]{str, 6303195427365L, objs3};
            MutableText mutableText4 = mutableText3;
            ChatHud chatHud4 = chatHud3;
            String str8 = "Staff Detected!";
            Object[] objs7 = (Object[])objs6[2];
            String str9 = str8;

            for (Object obj2 : objs7) {
               String str10;
               String str11;
               String str12;
               if (obj2 != null) {
                  String str13 = "\\{}";
                  str12 = obj2.toString();
                  str11 = str13;
                  str10 = str9;
               } else {
                  str12 = "null";
                  str11 = "\\{}";
                  str10 = str9;
               }

               str9 = str10.replaceFirst(str11, str12);
            }

            chatHud4.addMessage(mutableText4.append(Text.literal(str9).setStyle(Style.EMPTY.withColor(Formatting.RED))));
         }

         int n = integer;
         objs2 = new Object[]{83476882149184L, "Staff Detected!", new Object[0]};
         str = "Staff Detected!";
         objs3 = (Object[])objs2[2];
         if (MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud5 = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText5 = Text.empty().append(ChatUtil.chatPrefix);
            Object[] objs8 = new Object[]{str, 6303195427365L, objs3};
            MutableText mutableText6 = mutableText5;
            ChatHud chatHud6 = chatHud5;
            String str14 = "Staff Detected!";
            Object[] objs9 = (Object[])objs8[2];
            String str15 = str14;

            for (Object obj3 : objs9) {
               String str16;
               String str17;
               String str18;
               if (obj3 != null) {
                  String str19 = "\\{}";
                  str18 = obj3.toString();
                  str17 = str19;
                  str16 = str15;
               } else {
                  str18 = "null";
                  str17 = "\\{}";
                  str16 = str15;
               }

               str15 = str16.replaceFirst(str17, str18);
            }

            chatHud6.addMessage(mutableText6.append(Text.literal(str15).setStyle(Style.EMPTY.withColor(Formatting.RED))));
         }

         if (this.autoHub.getValue()) {
            MinecraftClient minecraftClient;
            if (n != 0) {
               minecraftClient = Module.minecraftClient;
            } else {
               if (Module.minecraftClient.player == null) {
                  return;
               }

               minecraftClient = Module.minecraftClient;
            }

            ClientPlayNetworkHandler networkHandler = minecraftClient.getNetworkHandler();
            Object obj4;
            if (n != 0) {
               obj4 = networkHandler;
            } else {
               if (networkHandler == null) {
                  return;
               }

               obj4 = this.hubCommand.getValue();
            }

            String str20 = ((String)obj4).trim();
            boolean empty = str20.isEmpty();
            boolean flag;
            if (n != 0) {
               flag = empty;
            } else {
               if (empty) {
                  return;
               }

               String str21 = "Auto Hub → " + str20;
               long l = 83476882149184L;
               Object[] objs10 = new Object[0];
               String str22 = str21;
               str = str22;
               objs3 = objs10;
               if (str != null && MinecraftClient.getInstance().inGameHud != null) {
                  ChatHud chatHud7 = MinecraftClient.getInstance().inGameHud.getChatHud();
                  MutableText mutableText7 = Text.empty().append(ChatUtil.chatPrefix);
                  ChatHud chatHud8 = chatHud7;
                  String str23 = str;
                  Object[] objs11 = objs3;
                  String str24 = str23;

                  for (Object obj5 : objs11) {
                     String str25;
                     String str26;
                     String str27;
                     if (obj5 != null) {
                        String str28 = "\\{}";
                        str27 = obj5.toString();
                        str26 = str28;
                        str25 = str24;
                     } else {
                        str27 = "null";
                        str26 = "\\{}";
                        str25 = str24;
                     }

                     str24 = str25.replaceFirst(str26, str27);
                  }

                  chatHud8.addMessage(mutableText7.append(Text.literal(str24).setStyle(Style.EMPTY.withColor(Formatting.RED))));
               }

               flag = str20.startsWith("/");
            }

            label81: {
               if (n == 0) {
                  if (!flag) {
                     break label81;
                  }

                  boolean flag2 = Module.minecraftClient.getNetworkHandler().sendCommand(str20.substring(1));
               }

               if (n == 0) {
                  return;
               }
            }

            Module.minecraftClient.getNetworkHandler().sendChatMessage(str20);
         }
      }
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacket() instanceof TeamS2CPacket teamS2CPacket) {
         Iterator<String> stringIterator = teamS2CPacket.getPlayerNames().iterator();

         while (true) {
            int n;
            String str;
            boolean flag;
            while (true) {
               Object obj;
               while (true) {
                  MinecraftClient minecraftClient;
                  while (true) {
                     if (!stringIterator.hasNext()) {
                        return;
                     }

                     String str2 = stringIterator.next();
                     if (this.staffNameList.contains(str2)) {
                        Object[] objs = new Object[]{138991776169143L, str2};
                        Object[] objs2 = new Object[]{83476882149184L, "Staff Detected!", new Object[0]};
                        String str3 = "Staff Detected!";
                        Object[] objs3 = (Object[])objs2[2];
                        if (MinecraftClient.getInstance().inGameHud != null) {
                           ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
                           MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
                           Object[] objs4 = new Object[]{str3, 6303195427365L, objs3};
                           MutableText mutableText2 = mutableText;
                           ChatHud chatHud2 = chatHud;
                           String str4 = "Staff Detected!";
                           Object[] objs5 = (Object[])objs4[2];
                           String str5 = str4;

                           for (Object obj2 : objs5) {
                              String str6;
                              String str7;
                              String str8;
                              if (obj2 != null) {
                                 String str9 = "\\{}";
                                 str8 = obj2.toString();
                                 str7 = str9;
                                 str6 = str5;
                              } else {
                                 str8 = "null";
                                 str7 = "\\{}";
                                 str6 = str5;
                              }

                              str5 = str6.replaceFirst(str7, str8);
                           }

                           chatHud2.addMessage(mutableText2.append(Text.literal(str5).setStyle(Style.EMPTY.withColor(Formatting.RED))));
                        }

                        objs2 = new Object[]{83476882149184L, "Staff Detected!", new Object[0]};
                        Integer integer = 0;
                        str3 = "Staff Detected!";
                        objs3 = (Object[])objs2[2];
                        if (MinecraftClient.getInstance().inGameHud != null) {
                           ChatHud chatHud3 = MinecraftClient.getInstance().inGameHud.getChatHud();
                           MutableText mutableText3 = Text.empty().append(ChatUtil.chatPrefix);
                           Object[] objs6 = new Object[]{str3, 6303195427365L, objs3};
                           MutableText mutableText4 = mutableText3;
                           ChatHud chatHud4 = chatHud3;
                           String str10 = "Staff Detected!";
                           Object[] objs7 = (Object[])objs6[2];
                           String str11 = str10;

                           for (Object obj3 : objs7) {
                              String str12;
                              String str13;
                              String str14;
                              if (obj3 != null) {
                                 String str15 = "\\{}";
                                 str14 = obj3.toString();
                                 str13 = str15;
                                 str12 = str11;
                              } else {
                                 str14 = "null";
                                 str13 = "\\{}";
                                 str12 = str11;
                              }

                              str11 = str12.replaceFirst(str13, str14);
                           }

                           chatHud4.addMessage(mutableText4.append(Text.literal(str11).setStyle(Style.EMPTY.withColor(Formatting.RED))));
                        }

                        n = integer;
                        objs2 = new Object[]{83476882149184L, "Staff Detected!", new Object[0]};
                        str3 = "Staff Detected!";
                        objs3 = (Object[])objs2[2];
                        if (MinecraftClient.getInstance().inGameHud != null) {
                           ChatHud chatHud5 = MinecraftClient.getInstance().inGameHud.getChatHud();
                           MutableText mutableText5 = Text.empty().append(ChatUtil.chatPrefix);
                           Object[] objs8 = new Object[]{str3, 6303195427365L, objs3};
                           MutableText mutableText6 = mutableText5;
                           ChatHud chatHud6 = chatHud5;
                           String str16 = "Staff Detected!";
                           Object[] objs9 = (Object[])objs8[2];
                           String str17 = str16;

                           for (Object obj4 : objs9) {
                              String str18;
                              String str19;
                              String str20;
                              if (obj4 != null) {
                                 String str21 = "\\{}";
                                 str20 = obj4.toString();
                                 str19 = str21;
                                 str18 = str17;
                              } else {
                                 str20 = "null";
                                 str19 = "\\{}";
                                 str18 = str17;
                              }

                              str17 = str18.replaceFirst(str19, str20);
                           }

                           chatHud6.addMessage(mutableText6.append(Text.literal(str17).setStyle(Style.EMPTY.withColor(Formatting.RED))));
                        }

                        if (this.autoHub.getValue()) {
                           if (n != 0) {
                              minecraftClient = Module.minecraftClient;
                              break;
                           }

                           if (Module.minecraftClient.player != null) {
                              minecraftClient = Module.minecraftClient;
                              break;
                           }
                        }
                     }
                  }

                  ClientPlayNetworkHandler networkHandler = minecraftClient.getNetworkHandler();
                  if (n != 0) {
                     obj = networkHandler;
                     break;
                  }

                  if (networkHandler != null) {
                     obj = this.hubCommand.getValue();
                     break;
                  }
               }

               str = ((String)obj).trim();
               boolean empty = str.isEmpty();
               if (n != 0) {
                  flag = empty;
                  break;
               }

               if (!empty) {
                  String str22 = "Auto Hub → " + str;
                  long l = 83476882149184L;
                  Object[] objs10 = new Object[0];
                  String str23 = str22;
                  String str24 = str23;
                  Object[] objs11 = objs10;
                  if (str24 != null && MinecraftClient.getInstance().inGameHud != null) {
                     ChatHud chatHud7 = MinecraftClient.getInstance().inGameHud.getChatHud();
                     MutableText mutableText7 = Text.empty().append(ChatUtil.chatPrefix);
                     ChatHud chatHud8 = chatHud7;
                     String str25 = str24;
                     Object[] objs12 = objs11;
                     String str26 = str25;

                     for (Object obj5 : objs12) {
                        String str27;
                        String str28;
                        String str29;
                        if (obj5 != null) {
                           String str30 = "\\{}";
                           str29 = obj5.toString();
                           str28 = str30;
                           str27 = str26;
                        } else {
                           str29 = "null";
                           str28 = "\\{}";
                           str27 = str26;
                        }

                        str26 = str27.replaceFirst(str28, str29);
                     }

                     chatHud8.addMessage(mutableText7.append(Text.literal(str26).setStyle(Style.EMPTY.withColor(Formatting.RED))));
                  }

                  flag = str.startsWith("/");
                  break;
               }
            }

            label155: {
               if (n == 0) {
                  if (!flag) {
                     break label155;
                  }

                  boolean flag2 = Module.minecraftClient.getNetworkHandler().sendCommand(str.substring(1));
               }

               if (n == 0) {
                  continue;
               }
            }

            Module.minecraftClient.getNetworkHandler().sendChatMessage(str);
         }
      }
   }
}
