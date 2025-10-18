package com.github.maximtereshchenko.aster;

import com.github.maximtereshchenko.aster.api.command.AsterCommand;
import com.github.maximtereshchenko.aster.api.port.Approval;
import com.github.maximtereshchenko.aster.api.port.Approved;
import com.github.maximtereshchenko.aster.api.port.Guard;
import com.github.maximtereshchenko.aster.api.port.Rejected;
import com.github.maximtereshchenko.aster.api.state.SessionState;

final class FakeGuard implements Guard {

    private Approval approval = new Approved();

    @Override
    public Approval approval(AsterCommand asterCommand, SessionState state) {
        var result = approval;
        if (approval instanceof Rejected) {
            approval = new Approved();
        }
        return result;
    }

    void rejectNext() {
        approval = new Rejected("");
    }
}
