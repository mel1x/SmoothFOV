package dev.smoothfov.core;

public final class FovContext {
    public double horizontalSpeed;
    public double verticalSpeed;
    public double height;
    public boolean sprinting;
    public boolean fallFlying;
    public boolean swimming;
    public boolean underwater;
    public boolean passenger;

    public FovContext(
        double horizontalSpeed,
        double verticalSpeed,
        double height,
        boolean sprinting,
        boolean fallFlying,
        boolean swimming,
        boolean underwater,
        boolean passenger
    ) {
        set(horizontalSpeed, verticalSpeed, height, sprinting, fallFlying, swimming, underwater, passenger);
    }

    public FovContext set(
        double horizontalSpeed,
        double verticalSpeed,
        double height,
        boolean sprinting,
        boolean fallFlying,
        boolean swimming,
        boolean underwater,
        boolean passenger
    ) {
        this.horizontalSpeed = horizontalSpeed;
        this.verticalSpeed = verticalSpeed;
        this.height = height;
        this.sprinting = sprinting;
        this.fallFlying = fallFlying;
        this.swimming = swimming;
        this.underwater = underwater;
        this.passenger = passenger;
        return this;
    }
}
