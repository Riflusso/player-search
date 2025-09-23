/*
 *
 *     Copyright (C) 2023 Calum (mineblock11), enjarai
 *
 *     This library is free software; you can redistribute it and/or
 *     modify it under the terms of the GNU Lesser General Public
 *     License as published by the Free Software Foundation; either
 *     version 2.1 of the License, or (at your option) any later version.
 *
 *     This library is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *     Lesser General Public License for more details.
 *
 *     You should have received a copy of the GNU Lesser General Public
 *     License along with this library; if not, write to the Free Software
 *     Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301
 *     USA
 */

package io.github.kgriff0n.util;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

//Credits: https://github.com/enjarai/show-me-your-skin
public class GuiEntityRenderer {
    /**
     * Render a player in the GUI.
     */
    public static void drawEntity(DrawContext context, int x1, int y1, int x2, int y2, int size, double mouseX, double mouseY, LivingEntity entity) {
        float x = (x1 + x2) / 2.0F;
        float y = (y1 + y2) / 2.0F;
        float yaw = (float)Math.atan((x - mouseX) / 40.0F);
        float pitch = (float)Math.atan((y - mouseY) / 40.0F);
        Quaternionf entityRotation = new Quaternionf().rotateZ((float) Math.PI);
        Quaternionf pitchRotation = new Quaternionf().rotateX(pitch * 20.0F * 0.017453292F);
        entityRotation.mul(pitchRotation);
        float oldBodyYaw = entity.bodyYaw;
        float oldYaw = entity.getYaw();
        float oldPitch = entity.getPitch();
        float oldPrevHeadYaw = entity.lastHeadYaw;
        float oldHeadYaw = entity.headYaw;
        entity.bodyYaw = 180.0F + yaw * 20.0F;
        entity.setYaw(180.0F + yaw * 40.0F);
        entity.setPitch(-pitch * 20.0F);
        entity.headYaw = entity.getYaw();
        entity.lastHeadYaw = entity.getYaw();
        float o = entity.getScale();
        Vector3f vector3f = new Vector3f(0.0F, entity.getHeight() / 2.0F + o, 0.0F);
        float p = (float) size / o;
        InventoryScreen.drawEntity(context, x1, y1, x2, y2, p, vector3f, entityRotation, pitchRotation, entity);
        entity.bodyYaw = oldBodyYaw;
        entity.setYaw(oldYaw);
        entity.setPitch(oldPitch);
        entity.lastHeadYaw = oldPrevHeadYaw;
        entity.headYaw = oldHeadYaw;
    }
}