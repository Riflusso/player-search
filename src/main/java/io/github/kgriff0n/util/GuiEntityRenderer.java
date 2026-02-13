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

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

//Credits: https://github.com/enjarai/show-me-your-skin
public class GuiEntityRenderer {
    /**
     * Render a player in the GUI.
     */
    public static void drawEntity(DrawContext context, int x1, int y1, int x2, int y2, int size, double mouseX, double mouseY, LivingEntity entity) {
        float centerX = (x1 + x2) / 2.0F;
        float centerY = (y1 + y2) / 2.0F;
        float xAngle = (float)Math.atan((centerX - mouseX) / 40.0F);
        float yAngle = (float)Math.atan((centerY - mouseY) / 40.0F);
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI);
        Quaternionf xRotation = new Quaternionf().rotateX(yAngle * 20.0F * 0.017453292F);
        rotation.mul(xRotation);
        EntityRenderState entityRenderState = drawEntity(entity);
        if (entityRenderState instanceof LivingEntityRenderState livingEntityRenderState) {
            livingEntityRenderState.bodyYaw = 180.0F + xAngle * 20.0F;
            livingEntityRenderState.relativeHeadYaw = xAngle * 20.0F;
            if (livingEntityRenderState.pose != EntityPose.GLIDING) {
                livingEntityRenderState.pitch = -yAngle * 20.0F;
            } else {
                livingEntityRenderState.pitch = 0.0F;
            }

            livingEntityRenderState.width = livingEntityRenderState.width / livingEntityRenderState.baseScale;
            livingEntityRenderState.height = livingEntityRenderState.height / livingEntityRenderState.baseScale;
            livingEntityRenderState.baseScale = 1.0F;
        }

        float o = entity.getScale();
        Vector3f translation = new Vector3f(0.0F, entityRenderState.height / 2.0F + o, 0.0F);
        float p = (float) size / o;
        context.addEntity(entityRenderState, p, translation, rotation, xRotation, x1, y1, x2, y2);
    }

    private static EntityRenderState drawEntity(LivingEntity entity) {
        EntityRenderManager entityRenderManager = MinecraftClient.getInstance().getEntityRenderDispatcher();
        EntityRenderer<? super LivingEntity, ?> entityRenderer = entityRenderManager.getRenderer(entity);
        EntityRenderState entityRenderState = entityRenderer.getAndUpdateRenderState(entity, 1.0F);
        entityRenderState.light = 15728880;
        entityRenderState.shadowPieces.clear();
        entityRenderState.outlineColor = 0;
        return entityRenderState;
    }
}