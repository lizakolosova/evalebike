import { handlePatchForm } from './patch-user.js';

handlePatchForm({
    endpointPrefix: 'admins',
    idAttr: 'data-admin-id',
    onSuccess: () => window.location.reload()
});