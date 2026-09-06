# Original Hilleri assets

`ElmoMobi.java` and `texture.png` are unmodified copies of the user-supplied files in `C:/Modding/Minecraft/ElmonMobi`.

The 32 × 32 texture is copied byte-for-byte to `src/main/resources/assets/hilleri/textures/entity/hilleri.png`.

The Java export contains 14 cubes: a body, ten legs, a tail, and two ears. Its `Head` group contains only the ears, and its animation method is empty. The neighboring `C:/Modding/Minecraft/ElmoMobi.bbmodel` was also inspected and contains no animations.

`HilleriModel` preserves the original cube dimensions, neutral positions, rotations, and UV coordinates. The only hierarchy extension is ten named leg joints so the original leg cubes can move independently. The original `Body`, `Tail`, `Tail_cube_r1`, `Head`, `Left_Ear_r1`, and `Right_Ear_r1` names remain.

No source assets outside this repository have been modified. All rights to the supplied artwork remain with its owner.
