import { handlePatchForm } from './patch-user.js';

handlePatchForm({
    endpointPrefix: 'technicians',
    idAttr: 'data-technician-id',
    onSuccess: () => window.location.reload()
});
