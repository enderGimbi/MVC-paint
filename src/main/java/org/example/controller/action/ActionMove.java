package org.example.controller.action;

import org.example.model.Model;
import org.example.model.MyShape;

import java.awt.*;

public class ActionMove extends Action implements Cloneable {
    private final Model model;
    private MyShape currentShape;
    private double totalDx = 0;
    private double totalDy = 0;

    public ActionMove(Model model) {
        this.model = model;
    }

    public void moveShape(Point point) {
        if (pressedPoint != null && currentShape != null) {
            double dx = point.x - pressedPoint.getX();
            double dy = point.y - pressedPoint.getY();

            totalDx += dx;
            totalDy += dy;

            Point firstPoint = new Point((int) currentShape.getFirstPoint().getX(), (int) currentShape.getFirstPoint().getY());
            Point secondPoint = new Point((int) currentShape.getSecondPoint().getX(), (int) currentShape.getSecondPoint().getY());
            firstPoint.translate((int) dx, (int) dy);
            secondPoint.translate((int) dx, (int) dy);

            currentShape.setFrame(firstPoint, secondPoint);
            pressedPoint = point;
        }
    }

    public void chooseShape(Point point) {
        currentShape = null;
        if (model.getShapesList().isEmpty()) {
            return;
        }

        for (int i = model.getShapesList().size() - 1; i > -1; i--) {
            MyShape shape = model.getShapesList().get(i);
            if (isCursorOnShape(shape, point)) {
                currentShape = shape;
                pressedPoint = point;
            }
        }
    }

    private boolean isCursorOnShape(MyShape shape, Point point) {
        if (shape == null || point == null) {
            return false;
        }
        return shape.getShape().contains(point);
    }

    @Override
    public void mousePressed(Point point) {
        this.chooseShape(point);
    }

    @Override
    public void mouseDragged(Point point) {
        this.moveShape(point);
    }

    @Override
    public void execute() {
        if (currentShape != null) {
            shiftShape((int) totalDx, (int) totalDy);
        }
        model.notifyObservers();
    }

    @Override
    public void unexecute() {
        if (currentShape != null) {
            shiftShape((int) -totalDx, (int) -totalDy);
        }
        model.notifyObservers();
    }

    private void shiftShape(int dx, int dy) {
        Point firstPoint = new Point((int) currentShape.getFirstPoint().getX(), (int) currentShape.getFirstPoint().getY());
        Point seconfPoint = new Point((int) currentShape.getSecondPoint().getX(), (int) currentShape.getSecondPoint().getY());
        firstPoint.translate(dx, dy);
        seconfPoint.translate(dx, dy);
        currentShape.setFrame(firstPoint, seconfPoint);
    }

    @Override
    public ActionMove clone() {
        return (ActionMove) super.clone();
    }
}
