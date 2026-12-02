package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.platform.services.IClientHelper;

/** Client-only service, see {@link Services}. Only touched from client code. */
public final class ClientServices {
    public static final IClientHelper CLIENT = Services.load(IClientHelper.class);

    private ClientServices() {}
}
