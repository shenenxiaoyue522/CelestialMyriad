fill ~-8 ~-1 ~-3 ~8 ~-1 ~11 minecraft:polished_deepslate
fill ~-7 ~-1 ~-2 ~7 ~-1 ~10 minecraft:deepslate_tiles
fill ~-1 ~-1 ~-2 ~1 ~-1 ~8 minecraft:polished_deepslate
fill ~-4 ~-1 ~2 ~4 ~-1 ~6 minecraft:deepslate_bricks
place template celestial_myriad:byakuya/small ~-2 ~-1 ~2
setblock ~-4 ~ ~2 celestial_myriad:byakuya_star_lamp
setblock ~-2 ~ ~0 celestial_myriad:wand_desk
setblock ~2 ~ ~0 celestial_myriad:seal_press
setblock ~4 ~ ~2 celestial_myriad:byakuya_star_lamp
setblock ~-4 ~ ~6 celestial_myriad:byakuya_star_lamp
setblock ~4 ~ ~6 celestial_myriad:byakuya_star_lamp
fill ~5 ~ ~0 ~5 ~ ~7 minecraft:polished_deepslate_wall
fill ~7 ~ ~0 ~7 ~ ~7 minecraft:polished_deepslate_wall
setblock ~6 ~ ~7 minecraft:polished_deepslate
fill ~5 ~ ~-1 ~7 ~2 ~-1 minecraft:polished_deepslate
fill ~5 ~1 ~0 ~5 ~2 ~0 minecraft:polished_deepslate
fill ~7 ~1 ~0 ~7 ~2 ~0 minecraft:polished_deepslate
setblock ~6 ~-1 ~0 minecraft:polished_deepslate
setblock ~6 ~2 ~0 minecraft:water
fill ~-6 ~-1 ~9 ~-3 ~-1 ~10 minecraft:air
fill ~-6 ~-2 ~9 ~-3 ~-2 ~10 minecraft:blue_stained_glass
fill ~-8 ~-1 ~9 ~-7 ~-1 ~10 minecraft:cyan_terracotta
fill ~-2 ~-1 ~9 ~-1 ~-1 ~10 minecraft:cyan_terracotta
setblock ~-5 ~ ~1 minecraft:smooth_stone
setblock ~-5 ~1 ~1 minecraft:target
setblock ~-7 ~ ~1 minecraft:smooth_stone
setblock ~-7 ~1 ~1 minecraft:sea_lantern
function celestial_myriad:playtest/kit
tp @s ~0.5 ~ ~-1.5 0 9
tellraw @s [{"text":"◆ 白夜试玩场 / Byakuya Playtest","color":"aqua"},{"text":" · "},{"text":"右键法杖刻印台开始 / Use the Wand Desk first","color":"gray"}]
