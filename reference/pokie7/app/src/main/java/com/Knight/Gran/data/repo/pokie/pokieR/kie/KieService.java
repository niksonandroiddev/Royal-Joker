package com.Knight.Gran.data.repo.pokie.pokieR.kie;

import static com.Knight.Gran.utils.content.Content.pokie;

import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

public interface KieService extends IInterface {

    Bundle getInstallReferrer(Bundle var1) throws RemoteException;

    abstract class Stub extends Binder implements KieService {

        private static final String DESCRIPTOR = pokie(new int[]{
                99,111,109,46,103,111,111,103,108,101,46,97,110,100,114,111,105,100,46,102,105,110,115,107,121,46,
                101,120,116,101,114,110,97,108,114,101,102,101,114,114,101,114,46,73,71,101,116,73,110,115,116,97,
                108,108,82,101,102,101,114,114,101,114,83,101,114,118,105,99,101
        });

        static final int TRANSACTION_getInstallReferrer = 1;

        public Stub() {
            this.attachInterface(this, DESCRIPTOR);
        }

        public static KieService asInterface(IBinder obj) {
            if (obj == null) return null;

            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            return (iin instanceof KieService)
                    ? (KieService) iin
                    : new Proxy(obj);
        }

        @Override
        public IBinder asBinder() {
            return this;
        }

        @Override
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags)
                throws RemoteException {

            switch (code) {
                case TRANSACTION_getInstallReferrer: {
                    data.enforceInterface(DESCRIPTOR);

                    Bundle _arg0 = data.readInt() != 0
                            ? Bundle.CREATOR.createFromParcel(data)
                            : null;

                    Bundle _result = this.getInstallReferrer(_arg0);
                    reply.writeNoException();

                    if (_result != null) {
                        reply.writeInt(1);
                        _result.writeToParcel(reply, 1);
                    } else {
                        reply.writeInt(0);
                    }
                    return true;
                }

                case 1598968902: {
                    reply.writeString(DESCRIPTOR);
                    return true;
                }

                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements KieService {

            private final IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override
            public IBinder asBinder() {
                return mRemote;
            }

            public String getInterfaceDescriptor() {
                return DESCRIPTOR;
            }

            @Override
            public Bundle getInstallReferrer(Bundle parameters) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                Bundle _result;

                try {
                    _data.writeInterfaceToken(DESCRIPTOR);

                    if (parameters != null) {
                        _data.writeInt(1);
                        parameters.writeToParcel(_data, 0);
                    } else {
                        _data.writeInt(0);
                    }

                    mRemote.transact(TRANSACTION_getInstallReferrer, _data, _reply, 0);
                    _reply.readException();

                    _result = _reply.readInt() != 0
                            ? Bundle.CREATOR.createFromParcel(_reply)
                            : null;

                } finally {
                    _reply.recycle();
                    _data.recycle();
                }

                return _result;
            }
        }
    }
}
