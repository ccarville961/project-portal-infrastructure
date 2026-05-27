const {
    S3Client,
    HeadObjectCommand,
    CopyObjectCommand,
    DeleteObjectCommand,
} = require("@aws-sdk/client-s3");

const s3 = new S3Client({});

const uploadPrefix = process.env.UPLOAD_PREFIX || "uploads/";
const cleanPrefix = process.env.CLEAN_PREFIX || "clean/";
const quarantinePrefix = process.env.QUARANTINE_PREFIX || "quarantine/";

exports.handler = async (event) => {
    console.log("Event received:", JSON.stringify(event));

    if (event.source === "aws.guardduty") {
        return handleGuardDutyScanResult(event);
    }

    return handleSqsUploadEvent(event);
};

async function handleSqsUploadEvent(event) {
    for (const record of event.Records || []) {
        const body = JSON.parse(record.body);

        for (const s3Record of body.Records || []) {
            const bucket = s3Record.s3.bucket.name;
            const key = decodeURIComponent(s3Record.s3.object.key.replace(/\+/g, " "));

            await logObjectMetadata(bucket, key);
        }
    }

    return {};
}

async function handleGuardDutyScanResult(event) {
    const detail = event.detail || {};

    const bucket =
        detail.s3ObjectDetails?.bucketName ||
        detail.bucketName;

    const key =
        detail.s3ObjectDetails?.objectKey ||
        detail.objectKey;

    const scanStatus =
        detail.scanResultDetails?.scanResultStatus ||
        detail.scanResultStatus ||
        "UNKNOWN";

    if (!bucket || !key) {
        console.log("GuardDuty event missing bucket or key:", JSON.stringify(detail));
        return {};
    }

    const decodedKey = decodeURIComponent(key.replace(/\+/g, " "));

    if (!decodedKey.startsWith(uploadPrefix)) {
        console.log(`Skipping GuardDuty result outside upload prefix: ${decodedKey}`);
        return {};
    }

    if (scanStatus === "NO_THREATS_FOUND") {
        await moveObject(bucket, decodedKey, decodedKey.replace(uploadPrefix, cleanPrefix));
        return {};
    }

    await moveObject(bucket, decodedKey, decodedKey.replace(uploadPrefix, quarantinePrefix));
    return {};
}

async function logObjectMetadata(bucket, key) {
    if (!key.startsWith(uploadPrefix)) {
        console.log(`Skipping object outside upload prefix: ${key}`);
        return;
    }

    const metadata = await s3.send(
        new HeadObjectCommand({
            Bucket: bucket,
            Key: key,
        }),
    );

    console.log("Object metadata:", {
        bucket,
        key,
        contentType: metadata.ContentType,
        contentLength: metadata.ContentLength,
        userMetadata: metadata.Metadata,
    });
}

async function moveObject(bucket, sourceKey, destinationKey) {
    await s3.send(
        new CopyObjectCommand({
            Bucket: bucket,
            CopySource: `${bucket}/${encodeURIComponent(sourceKey)}`,
            Key: destinationKey,
            MetadataDirective: "COPY",
        }),
    );

    await s3.send(
        new DeleteObjectCommand({
            Bucket: bucket,
            Key: sourceKey,
        }),
    );

    console.log(`Moved ${sourceKey} to ${destinationKey}`);
}
