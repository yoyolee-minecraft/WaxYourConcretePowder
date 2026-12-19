# Wax Your Concrete Powder

Wax concrete powder with honeycomb, just like copper. Waxed powder never hardens into concrete, no matter how much water touches it.

**Server-side only.** Players can join with a vanilla client, nothing to install.

## Features

| Action | Result |
|---|---|
| Right-click concrete powder with **honeycomb** | Waxes it (uses 1 honeycomb, free in Creative) |
| Right-click waxed powder with **honeycomb** | Shows "already waxed" above the hotbar, nothing is used |
| Right-click waxed powder with an **axe** | Removes the wax (uses 1 durability) |
| **Dispenser** with honeycomb facing concrete powder | Waxes it automatically |

Waxed concrete powder:

- Stays powder next to water, under flowing water, and when it falls into water
- Still obeys gravity, and keeps its wax while falling. In water it sinks to the bottom like sand
- Keeps its wax when pushed or pulled by pistons
- Drops a **waxed item** when mined or blown up. Place it again and it is still waxed, even right next to water or inside it
- Works on concrete powder that already exists in your world, no conversion needed

Waxing plays the vanilla wax sounds and particles, so every player sees and hears it.

## Server-side only

The mod keeps all of its data on the server, so vanilla clients can join, wax and unwax.

For singleplayer, install it (with Fabric API) on your own game, because singleplayer runs its own server.

## Safe to remove

Waxed powder is still the vanilla concrete powder block. The wax is stored separately in the chunk data. If you remove the mod:

- Your world loads normally and no blocks disappear
- Waxed powder becomes normal powder and hardens in water again
- Waxed items in inventories keep their label and stack only with each other. Place one and mine it again to get a normal item back

## Good to know

- Waxed and unwaxed powder look the same, because a vanilla client cannot draw a difference. Right-click with honeycomb to check
- The "already waxed" message follows the player's game language (English, 繁體中文 or 简体中文). The label on waxed items is always "已上蠟 (Waxed)"
- Picking a waxed block with middle-click in Creative gives a normal item

## Requirements

- Minecraft 26.3
- Fabric Loader 0.20.1 or newer
- [Fabric API](https://modrinth.com/mod/fabric-api)
- Java 25

---

# 繁體中文

用蜂巢幫混凝土粉末上蠟，操作方式和幫銅上蠟一樣。上蠟後的粉末碰到水也不會變成混凝土。

**只需要裝在伺服器上**，玩家用原版客戶端就能進入遊玩。

## 功能

| 操作 | 結果 |
|---|---|
| 拿**蜂巢**右鍵混凝土粉末 | 上蠟，消耗 1 個蜂巢（創造模式不消耗） |
| 拿**蜂巢**右鍵已上蠟的粉末 | 快捷欄上方顯示「已經上蠟」，不消耗 |
| 拿**斧頭**右鍵已上蠟的粉末 | 除蠟，扣 1 點耐久 |
| 裝蜂巢的**發射器**面對粉末 | 自動上蠟 |

上蠟後的混凝土粉末：

- 旁邊有水、水流過來、掉進水裡，都維持粉末
- 一樣會受重力掉落，掉落中仍保有蠟，掉進水裡會像沙子一樣沉到底
- 被活塞推動或拉動，蠟會跟著移動
- 挖掉或被炸掉時，掉出**帶著蠟的物品**，放回去仍是已上蠟，放在水邊或水裡也一樣
- 世界中原本就有的混凝土粉末也能上蠟，不需要轉換存檔

上蠟和除蠟會播放原版的音效與粒子，所有玩家都看得到、聽得到。

## 只需要裝在伺服器

所有資料都存在伺服器，原版客戶端可以直接連線、上蠟、除蠟。

單人遊戲本身就會開一個內建伺服器，所以要在自己的遊戲裡安裝本模組和 Fabric API。

## 可以放心移除

已上蠟的粉末仍是原版的混凝土粉末方塊，蠟另外存在區塊資料裡。移除模組後：

- 世界正常讀取，方塊不會消失
- 已上蠟的粉末變回一般粉末，碰到水就照原版變成混凝土
- 背包裡帶著蠟的物品會保留說明文字，只能和同樣的物品堆疊；放下再挖起來，就會變回一般物品

## 注意事項

- 原版客戶端畫不出差異，已上蠟和沒上蠟的粉末外觀相同，可以拿蜂巢右鍵確認
- 「已經上蠟」的提示會依玩家的遊戲語言顯示繁體中文、簡體中文或英文；物品上的說明文字固定是「已上蠟 (Waxed)」
- 創造模式用滑鼠中鍵選取已上蠟的方塊，拿到的是一般物品

## 需求

- Minecraft 26.3
- Fabric Loader 0.20.1 以上
- [Fabric API](https://modrinth.com/mod/fabric-api)
- Java 25
